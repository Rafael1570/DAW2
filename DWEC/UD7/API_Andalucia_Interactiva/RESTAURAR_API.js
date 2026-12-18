"use strict";
const fs = require("node:fs");
const path = require("node:path");
const net = require("node:net");
// Reservar el puerto impide restaurar mientras la API está en funcionamiento.
const bloqueo = net.createServer();
bloqueo.on("error", () => {
    console.error("Detén primero la API (Ctrl+C). El puerto 3000 debe estar libre.");
    process.exitCode = 1;
});
bloqueo.listen(3000, "127.0.0.1", () => {
    const destino = path.join(__dirname, "monumentos.json");
    const temporal = destino + ".tmp";
    const carpeta = path.join(__dirname, "uploads");
    try {
        fs.copyFileSync(path.join(__dirname, "monumentos.original.json"), temporal);
        fs.renameSync(temporal, destino);
        fs.copyFileSync(path.join(__dirname,"usuarios.original.json"), path.join(__dirname,"usuarios.json.tmp"));
        fs.renameSync(path.join(__dirname,"usuarios.json.tmp"), path.join(__dirname,"usuarios.json"));
        fs.mkdirSync(carpeta, {recursive:true});
        for (const nombre of fs.readdirSync(carpeta)) {
            if (/^(?:monumento|usuario)-\d+\.(png|jpg|webp)$/.test(nombre)) fs.rmSync(path.join(carpeta,nombre), {force:true});
        }
        console.log("API restaurada: 24 monumentos originales. Usuario de prueba recuperado. Usuarios añadidos, favoritos e imágenes subidas eliminados.");
    } catch (e) {
        console.error("No se ha podido completar la restauración:", e.message);
        process.exitCode = 1;
    } finally { bloqueo.close(); }
});
