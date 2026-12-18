"use strict";
if (Number(process.versions.node.split(".")[0]) < 22) {
    console.error("Se requiere Node.js 22 o superior. Comprueba la versión con node -v.");
    process.exit(1);
}
const http = require("node:http");
const fs = require("node:fs");
const path = require("node:path");
const {randomBytes, scryptSync, timingSafeEqual} = require("node:crypto");
const catalogo = require("./monumentos.original.json");
const archivoCatalogo = path.join(__dirname, "monumentos.json");
const carpetaUploads = path.join(__dirname, "uploads");
fs.mkdirSync(carpetaUploads, {recursive: true});
const guardados = JSON.parse(fs.readFileSync(archivoCatalogo, "utf8"));
const host = "127.0.0.1";
const puerto = 3000;
const base = `http://${host}:${puerto}`;
const retraso = 1500;
const imagenGenerica = "/img/sin-imagen.svg";
const monumentos = guardados.map(m => ({...m, imagen: `${base}/${m.imagen}`}));
// El catálogo contiene rutas relativas; la API devuelve URLs absolutas.
function guardarCatalogo(registros) {
    const temporal = archivoCatalogo + ".tmp";
    try {
        fs.writeFileSync(temporal, JSON.stringify(registros, null, 4) + "\n", "utf8");
        fs.renameSync(temporal, archivoCatalogo);
    } catch (e) {
        try { fs.rmSync(temporal, {force:true}); } catch {}
        throw e;
    }
}
const archivoUsuarios = path.join(__dirname, "usuarios.json");
const usuarios = JSON.parse(fs.readFileSync(archivoUsuarios, "utf8"));
function guardarUsuarios(registros) {
    const temporal = archivoUsuarios + ".tmp";
    try {
        fs.writeFileSync(temporal, JSON.stringify(registros, null, 4) + "\n", "utf8");
        fs.renameSync(temporal, archivoUsuarios);
    } catch (e) {
        try { fs.rmSync(temporal, {force:true}); } catch {}
        throw e;
    }
}
function perfil(u) {
    return {id:u.id, nombre:u.nombre, email:u.email, provincia:u.provincia, foto:base + "/" + u.foto};
}
// Lectura limitada de cuerpos; los errores también son JSON.
function leerCuerpo(req,res,formato,procesar) {
    const contentType = req.headers["content-type"] || "";
    if (contentType.split(";")[0].trim().toLowerCase() !== formato) {
        req.resume(); return error(res,415,`Se requiere ${formato}.`);
    }
    const limite = formato === "multipart/form-data" ? 6*1024*1024 : 65536;
    const partes = []; let bytes = 0;
    req.on("data", parte => { bytes += parte.length; if (bytes <= limite) partes.push(parte); });
    req.on("error", () => { if (!res.headersSent && !res.destroyed) error(res,400,"No se ha podido leer el cuerpo."); });
    req.on("end", () => setTimeout(async () => {
        if (res.destroyed || res.writableEnded) return;
        if (bytes > limite) return error(res,413,"El cuerpo supera el tamaño permitido.");
        const cuerpo = Buffer.concat(partes);
        let datos;
        try {
            datos = formato === "multipart/form-data"
                ? await new Response(cuerpo,{headers:{"Content-Type":contentType}}).formData()
                : JSON.parse(cuerpo.toString("utf8"));
        } catch { return error(res,400,"Cuerpo no válido para el formato indicado."); }
        if (formato === "application/json" && (!datos || typeof datos !== "object" || Array.isArray(datos))) return error(res,400,"Se espera un objeto JSON.");
        try { await procesar(datos); }
        catch (e) { console.error(e); if (!res.headersSent && !res.destroyed) error(res,500,"Error interno del servidor."); }
    },retraso));
}
function registroUsuario(req,res) {
    return leerCuerpo(req,res,"multipart/form-data", async formulario => {
        const campos = ["nombre","email","password","provincia","foto"];
        const datos = Object.create(null);
        for (const [campo,valor] of formulario) {
            if (!campos.includes(campo) || Object.hasOwn(datos,campo)) return error(res,400,`Campo desconocido o repetido: ${campo}.`);
            datos[campo] = valor;
        }
        for (const campo of campos.slice(0,4)) {
            if (typeof datos[campo] !== "string" || !datos[campo].trim()) return error(res,400,`Campo obligatorio: ${campo}.`);
        }
        const nombre = datos.nombre.trim(), email = datos.email.trim().toLowerCase();
        if (nombre.length > 100) return error(res,400,"nombre admite como máximo 100 caracteres.");
        if (email.length > 254 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return error(res,400,"Email no válido.");
        if (datos.password.length < 6 || datos.password.length > 128) return error(res,400,"password debe tener entre 6 y 128 caracteres.");
        const provincia = listas["/provincias"].find(v => iguales(v,datos.provincia));
        if (!provincia) return error(res,400,"Provincia no válida. Consulta /provincias.");
        const archivo = datos.foto;
        if (!archivo || typeof archivo === "string" || !archivo.size) return error(res,400,"Debes adjuntar una foto.");
        if (archivo.size > 5*1024*1024) return error(res,413,"La foto supera los 5 MiB.");
        const buffer = Buffer.from(await archivo.arrayBuffer());
        const tipo = tipoImagen(buffer);
        if (!tipo || archivo.type !== tipo[0]) return error(res,415,"Solo se admiten fotos PNG, JPEG o WebP válidas.");
        if (res.destroyed || res.writableEnded) return;
        if (usuarios.some(u => u.email === email)) return error(res,409,"El email ya está registrado.");
        const id = Math.max(0,...usuarios.map(u => u.id)) + 1;
        const sal = randomBytes(16).toString("hex");
        const hash = scryptSync(datos.password,sal,64).toString("hex");
        const foto = `uploads/usuario-${id}.${tipo[1]}`;
        const u = {id,nombre,email,provincia,foto,sal,hash,favoritos:[]};
        const ruta = path.join(__dirname,foto);
        let escrita = false;
        try { fs.writeFileSync(ruta,buffer,{flag:"wx"}); escrita = true; guardarUsuarios([...usuarios,u]); }
        catch (e) { if (escrita) try { fs.rmSync(ruta,{force:true}); } catch {} throw e; }
        usuarios.push(u);
        console.log(`[ALTA] Usuario ${id}; foto: ${ruta}`);
        return json(res,201,perfil(u));
    });
}
function iniciarSesion(req,res) {
    return leerCuerpo(req,res,"application/json",datos => {
        if (Object.keys(datos).some(c => !["email","password"].includes(c)) || typeof datos.email !== "string" || typeof datos.password !== "string" || !datos.email.trim() || !datos.password || datos.password.length > 128) return error(res,400,"Envía email y password como cadenas válidas.");
        const u = usuarios.find(u => u.email === datos.email.trim().toLowerCase());
        if (!u || !timingSafeEqual(scryptSync(datos.password,u.sal,64),Buffer.from(u.hash,"hex"))) return error(res,401,"Email o contraseña incorrectos.");
        return json(res,200,perfil(u));
    });
}
function favoritosUsuario(u) {
    return u.favoritos.map(id => monumentos.find(m => m.id === id)).filter(Boolean);
}
function nuevoFavorito(req,res,u) {
    if (!u) { req.resume(); return error(res,404,"Usuario no encontrado."); }
    return leerCuerpo(req,res,"application/json",datos => {
        if (Object.keys(datos).length !== 1 || !Number.isSafeInteger(datos.monumentoId) || datos.monumentoId <= 0) return error(res,400,"Envía monumentoId como entero positivo.");
        const m = monumentos.find(m => m.id === datos.monumentoId);
        if (!m) return error(res,404,"Monumento no encontrado.");
        if (u.favoritos.includes(m.id)) return error(res,409,"El monumento ya está en favoritos.");
        const favoritos = [...u.favoritos,m.id];
        guardarUsuarios(usuarios.map(v => v.id === u.id ? {...v,favoritos} : v));
        u.favoritos = favoritos;
        return json(res,201,m);
    });
}
const rutasImagen = new Set([...catalogo.map(m => "/" + m.imagen), imagenGenerica, "/img/usuario-generico.svg"]);
const normalizar = valor => String(valor).normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase().trim();
const iguales = (a,b) => normalizar(a) === normalizar(b);
const opciones = campo => [...new Set(catalogo.map(m => m[campo]))].sort((a,b) => a.localeCompare(b,"es"));
const listas = {"/provincias": opciones("provincia"), "/categorias": opciones("categoria"), "/epocas": opciones("epoca")};
let siguienteId = Math.max(...guardados.map(m => m.id)) + 1;
function json(res, codigo, datos) {
    res.writeHead(codigo, {"Content-Type":"application/json; charset=utf-8"});
    res.end(JSON.stringify(datos, null, 2));
}
function error(res, codigo, mensaje) { json(res, codigo, {error: mensaje}); }
function servir(res, archivo, tipo) {
    fs.readFile(archivo, (err, datos) => {
        if (err) return error(res, 500, "No se ha podido leer el recurso local.");
        res.writeHead(200, {"Content-Type":tipo}); res.end(datos);
    });
}
// Regla didáctica: se exige application/json explícitamente, no basta */*.
function aceptaJson(req) {
    return (req.headers.accept || "").split(",").some(item => {
        const [tipo, ...params] = item.split(";").map(p => p.trim().toLowerCase());
        const q = params.find(p => /^q\s*=/.test(p));
        const calidad = q === undefined ? 1 : Number(q.split("=")[1]);
        return tipo === "application/json" && calidad > 0 && calidad <= 1;
    });
}
function buscar(params, res) {
    const permitidos = new Set(["provincia","categoria","epoca","duracionMax","nombre"]);
    for (const [clave, valor] of params) {
        if (!permitidos.has(clave)) return error(res,400,`Parámetro desconocido: ${clave}`);
        if (params.getAll(clave).length !== 1 || !valor.trim()) return error(res,400,`Valor vacío o repetido: ${clave}`);
    }
    let max = Infinity;
    if (params.has("duracionMax")) {
        const valor = params.get("duracionMax");
        if (!/^\d+$/.test(valor) || !Number.isSafeInteger(Number(valor))) return error(res,400,"duracionMax debe ser un entero no negativo.");
        max = Number(valor);
    }
    const resultado = monumentos.filter(m => {
        for (const [param,campo] of [["provincia","provincia"],["categoria","categoria"],["epoca","epoca"]]) {
            if (params.has(param) && !iguales(m[campo],params.get(param))) return false;
        }
        if (params.has("nombre") && !normalizar(m.nombre).includes(normalizar(params.get("nombre")))) return false;
        return m.duracion <= max;
    });
    json(res,200,resultado);
}
// Se utiliza el analizador multipart nativo de Node.js (sin paquetes externos).
function tipoImagen(buffer) {
    if (buffer.length >= 8 && buffer.subarray(0,8).equals(Buffer.from([137,80,78,71,13,10,26,10]))) return ["image/png","png"];
    if (buffer.length >= 3 && buffer[0] === 255 && buffer[1] === 216 && buffer[2] === 255) return ["image/jpeg","jpg"];
    if (buffer.length >= 12 && buffer.toString("ascii",0,4) === "RIFF" && buffer.toString("ascii",8,12) === "WEBP") return ["image/webp","webp"];
    return null;
}
function alta(req,res) {
    const contentType = req.headers["content-type"] || "";
    const formato = contentType.split(";")[0].trim().toLowerCase();
    const multipart = formato === "multipart/form-data";
    if (!multipart && formato !== "application/json") {
        req.resume(); return error(res,415,"Envía application/json o multipart/form-data.");
    }
    const partes = [];
    let bytes = 0;
    const limite = multipart ? 6 * 1024 * 1024 : 65536;
    req.on("data", parte => { bytes += parte.length; if (bytes <= limite) partes.push(parte); });
    req.on("error", () => { if (!res.headersSent && !res.destroyed) error(res,400,"No se ha podido leer el cuerpo de la petición."); });
    req.on("end", () => {
        setTimeout(async () => {
            if (res.destroyed || res.writableEnded) return;
            if (bytes > limite) return error(res,413,"El cuerpo supera el tamaño permitido.");
            try {
                let datos, archivo = null;
                const cuerpo = Buffer.concat(partes);
                if (multipart) {
                    let formulario;
                    try { formulario = await new Response(cuerpo,{headers:{"Content-Type":contentType}}).formData(); }
                    catch { return error(res,400,"Formulario multipart no válido. No establezcas Content-Type manualmente."); }
                    datos = Object.create(null);
                    for (const [campo,valor] of formulario) {
                        if (Object.hasOwn(datos,campo) || (campo === "imagen" && archivo !== null)) return error(res,400,`Campo repetido: ${campo}.`);
                        if (campo === "imagen") {
                            if (typeof valor === "string" || !valor.size) return error(res,400,"Debes seleccionar un archivo de imagen.");
                            archivo = valor;
                        } else {
                            if (typeof valor !== "string") return error(res,400,`El campo ${campo} debe ser texto.`);
                            datos[campo] = valor;
                        }
                    }
                    if (!archivo) return error(res,400,"Debes adjuntar una imagen en el campo imagen.");
                    if (typeof datos.duracion === "string" && /^\d+$/.test(datos.duracion.trim())) datos.duracion = Number(datos.duracion);
                } else {
                    try { datos = JSON.parse(cuerpo.toString("utf8")); }
                    catch { return error(res,400,"El cuerpo debe contener JSON válido."); }
                }
                if (!datos || typeof datos !== "object" || Array.isArray(datos)) return error(res,400,"Se espera un objeto de datos.");
                const campos = ["nombre","provincia","localidad","categoria","epoca","descripcion","duracion"];
                for (const campo of Object.keys(datos)) if (!campos.includes(campo)) return error(res,400,`Campo no permitido: ${campo}. El ID lo asigna el servidor; la imagen se adjunta mediante multipart.`);
                for (const campo of campos.slice(0,6)) if (typeof datos[campo] !== "string" || !datos[campo].trim()) return error(res,400,`El campo ${campo} es obligatorio y debe ser una cadena no vacía.`);
                if (!Number.isSafeInteger(datos.duracion) || datos.duracion <= 0) return error(res,400,"duracion debe ser un entero positivo (minutos).");
                const valores = {};
                for (const [campo,ruta] of [["provincia","/provincias"],["categoria","/categorias"],["epoca","/epocas"]]) {
                    valores[campo] = listas[ruta].find(v => iguales(v,datos[campo]));
                    if (!valores[campo]) return error(res,400,`Valor no válido para ${campo}. Consulta ${ruta}.`);
                }
                let imagen = imagenGenerica, buffer, tipo;
                if (archivo) {
                    if (archivo.size > 5 * 1024 * 1024) return error(res,413,"La imagen supera los 5 MiB permitidos.");
                    buffer = Buffer.from(await archivo.arrayBuffer());
                    tipo = tipoImagen(buffer);
                    if (!tipo || archivo.type !== tipo[0]) return error(res,415,"Solo se admiten archivos PNG, JPEG o WebP válidos.");

                }
                if (res.destroyed || res.writableEnded) return;
                // A partir de aquí no hay await: las altas se guardan secuencialmente.
                const id = siguienteId;
                if (archivo) imagen = `/uploads/monumento-${id}.${tipo[1]}`;
                const registro = {id, nombre:datos.nombre.trim(), provincia:valores.provincia, localidad:datos.localidad.trim(), categoria:valores.categoria, epoca:valores.epoca, descripcion:datos.descripcion.trim(), duracion:datos.duracion, imagen:imagen.slice(1)};
                const rutaArchivo = archivo ? path.join(carpetaUploads, path.basename(imagen)) : null;
                let archivoEscrito = false;
                try {
                    if (rutaArchivo) {
                        fs.writeFileSync(rutaArchivo, buffer, {flag:"wx"});
                        archivoEscrito = true;
                    }
                    guardarCatalogo([...guardados, registro]);
                } catch (e) {
                    if (archivoEscrito) {
                        try { fs.rmSync(rutaArchivo, {force:true}); } catch (limpieza) { console.error(limpieza); }
                    }
                    throw e;
                }
                guardados.push(registro);
                siguienteId++;
                const nuevo = {...registro, imagen:base + imagen};
                monumentos.push(nuevo);
                console.log(`[ALTA] Monumento ${id}: ${nuevo.nombre}`);
                if (rutaArchivo) console.log(`[IMAGEN GUARDADA] ${rutaArchivo}`);
                console.log(`[CATÁLOGO ACTUALIZADO] ${archivoCatalogo}`);
                res.setHeader("Location",`${base}/monumentos/${nuevo.id}`);
                return json(res,201,nuevo);
            } catch (e) { console.error(e); if (!res.headersSent && !res.destroyed) error(res,500,"Error interno del servidor."); }
        },retraso);
    });
}
const servidor = http.createServer((req,res) => {
    res.setHeader("Access-Control-Allow-Origin", "*");
    res.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
    res.setHeader("Access-Control-Allow-Headers", "Accept, Content-Type");
    res.setHeader("Access-Control-Expose-Headers", "Location");
    res.setHeader("Cache-Control", "no-store");
    if (req.method === "OPTIONS") { res.writeHead(204); return res.end(); }
    let url;
    try { url = new URL(req.url,base); } catch { return error(res,400,"URL no válida."); }
    const ruta = url.pathname.replace(/\/$/, "") || "/";
    if (req.method === "GET" && (ruta === "/" || ruta === "/documentacion")) return servir(res,path.join(__dirname,"documentacion.html"),"text/html; charset=utf-8");
    if (req.method === "GET" && rutasImagen.has(ruta)) return servir(res,path.join(__dirname,ruta.slice(1)),ruta.endsWith(".svg") ? "image/svg+xml" : "image/webp");
    if (req.method === "GET" && (ruta.startsWith("/uploads/") || ruta.startsWith("/subidas/"))) {
        // Solo se sirven archivos registrados; no se permiten rutas arbitrarias.
        const coincidencia = /^\/(?:uploads|subidas)\/((?:monumento|usuario)-\d+\.(png|jpg|webp))$/.exec(ruta);
        if (!coincidencia || !(guardados.some(m => m.imagen === "uploads/" + coincidencia[1]) || usuarios.some(u => u.foto === "uploads/" + coincidencia[1]))) return error(res,404,"Imagen no encontrada.");
        const tipos = {png:"image/png", jpg:"image/jpeg", webp:"image/webp"};
        res.setHeader("X-Content-Type-Options", "nosniff");
        return servir(res,path.join(carpetaUploads,coincidencia[1]),tipos[coincidencia[2]]);
    }
    if (!aceptaJson(req)) { req.resume(); return error(res,406,"Debes incluir la cabecera Accept: application/json."); }
    const rutaUsuario = /^\/usuarios\/(\d+)(\/favoritos)?$/.exec(ruta);
    if (req.method === "POST" && (["/usuarios","/login"].includes(ruta) || rutaUsuario?.[2])) {
        if (url.search) { req.resume(); return error(res,400,"Esta ruta no admite parámetros en la URL."); }
        if (ruta === "/usuarios") return registroUsuario(req,res);
        if (ruta === "/login") return iniciarSesion(req,res);
        return nuevoFavorito(req,res,usuarios.find(u => u.id === Number(rutaUsuario[1])));
    }
    if (req.method === "POST" && ruta === "/monumentos") {
        if (url.search) { req.resume(); return error(res,400,"El alta no admite parámetros en la URL."); }
        return alta(req,res);
    }
    if (req.method !== "GET") { req.resume(); res.setHeader("Allow",["/monumentos","/usuarios"].includes(ruta) || rutaUsuario?.[2] ? "GET, POST, OPTIONS" : ruta === "/login" ? "POST, OPTIONS" : "GET, OPTIONS"); return error(res,405,"Método no permitido para esta ruta."); }
    setTimeout(() => {
        if (ruta === "/login") { res.setHeader("Allow","POST, OPTIONS"); return error(res,405,"Método no permitido para esta ruta."); }
        if (ruta === "/usuarios" || rutaUsuario) {
            if (url.search) return error(res,400,"Esta ruta no admite parámetros en la URL.");
            if (ruta === "/usuarios") return json(res,200,usuarios.map(perfil));
            const u = usuarios.find(u => u.id === Number(rutaUsuario[1]));
            if (!u) return error(res,404,"Usuario no encontrado.");
            return json(res,200,rutaUsuario[2] ? favoritosUsuario(u) : perfil(u));
        }
        if (ruta === "/estado") return json(res,200,{estado:"activo",total:monumentos.length});
        if (ruta === "/monumentos") return buscar(url.searchParams,res);
        if (Object.hasOwn(listas,ruta)) return json(res,200,listas[ruta]);
        if (/^\/monumentos\/\d+$/.test(ruta)) {
            const m = monumentos.find(m => m.id === Number(ruta.split("/")[2]));
            return m ? json(res,200,m) : error(res,404,"Monumento no encontrado.");
        }
        return error(res,404,"Ruta no encontrada.");
    },retraso);
});
servidor.on("error", err => { console.error(err.code === "EADDRINUSE" ? "El puerto 3000 está ocupado. Cierra el otro servidor y vuelve a intentarlo." : err.message); process.exitCode = 1; });
servidor.listen(puerto,host,() => console.log(`\nANDALUCÍA INTERACTIVA PLUS | API REST local\n${monumentos.length} monumentos disponibles | ${usuarios.length} usuarios registrados\nDocumentación: ${base}/\nNo necesita Internet. Mantén esta terminal abierta.\nCtrl+C para detener el servidor. Las altas y las imágenes se conservan.\nImágenes nuevas: ${carpetaUploads}\nPara restaurar: detén el servidor y ejecuta node RESTAURAR_API.js.\n`));
