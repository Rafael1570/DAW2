"use strict";
// Práctica UD7 - Tienda Online.
// Desarrolla aquí el código JavaScript. Lee ENUNCIADO.md.

// ===== ELEMENTOS DEL HTML =====
// Se guardan una sola vez al cargar la página. Usamos const porque
// estas variables nunca se reasignan (siempre apuntan al mismo elemento).
const formLogin = document.querySelector("#formLogin");
const inputUsername = document.querySelector("#username");
const inputPassword = document.querySelector("#password");
const acceso = document.querySelector("#acceso");
const portal = document.querySelector("#portal");
const usuario = document.querySelector("#usuario");
const nombreUsuario = document.querySelector("#nombreUsuario");
const fotoUsuario = document.querySelector("#fotoUsuario");
// ANTES: mensajeLogin apuntaba a #cargaLogin. Son dos elementos distintos:
const mensajeLogin = document.querySelector("#mensajeLogin"); // donde va el texto de error
const cargaLogin = document.querySelector("#cargaLogin");     // el "Cargando…"

// ?delay=1500 hace que el servidor tarde 1,5 s, para poder ver el "Cargando…"
const ruta_base = "https://dummyjson.com/auth/login?delay=1500";

formLogin.addEventListener("submit", iniciarSesion);

// ===== 1. INICIO DE SESIÓN (POST) =====
async function iniciarSesion(event) {
    // Evita que el formulario recargue la página
    event.preventDefault();

    // Los VALORES se leen aquí dentro: así cogemos lo que el usuario
    // acaba de escribir al pulsar "Entrar". trim() quita espacios sobrantes.
    const username = inputUsername.value.trim();
    const password = inputPassword.value;

    // Limpiamos un posible error anterior y mostramos el indicador de carga
    mensajeLogin.textContent = "";
    mensajeLogin.classList.remove("error");
    cargaLogin.hidden = false;

    try {
        const response = await fetch(ruta_base, {
            // ANTES: no había method, así que se enviaba un GET y la API respondía 401.
            method: "POST",
            headers: {
                "Accept": "application/json",           // qué formato queremos recibir
                "Content-Type": "application/json"      // qué formato enviamos en el body
            },
            // El body tiene que ser TEXTO: JSON.stringify convierte el objeto en texto JSON.
            // { username, password } es lo mismo que { username: username, password: password }
            body: JSON.stringify({ username, password })
        });

        if (!response.ok) {
            // Error HTTP (p. ej. 400 con credenciales incorrectas).
            // La API manda un JSON con la propiedad "message" explicando el error.
            const error = await response.json();
            mensajeLogin.textContent = error.message;
            mensajeLogin.classList.add("error");
            return; // salimos: no mostramos el portal (el finally se ejecuta igualmente)
        }

        // ANTES: "data = ..." sin const daba ReferenceError por el "use strict".
        const data = await response.json();
        console.log(data);
        mostrar_datos(data);
    } catch (error) {
        // Aquí solo llegamos si no hay conexión (o la URL no existe)
        console.error(error);
        mensajeLogin.textContent = "No se ha podido conectar con el servidor.";
        mensajeLogin.classList.add("error");
    } finally {
        // finally se ejecuta SIEMPRE, haya ido bien o mal: ocultamos el "Cargando…"
        cargaLogin.hidden = true;
    }
}

// ANTES: hacía un for...of sobre "datos", pero la API devuelve UN OBJETO
// (un solo usuario), no un array, y un objeto no se puede recorrer con for...of.
// Accedemos directamente a sus propiedades.
function mostrar_datos(datos) {
    acceso.hidden = true;   // ocultamos el formulario de acceso
    portal.hidden = false;  // mostramos el portal
    usuario.hidden = false; // mostramos la cabecera del usuario

    nombreUsuario.textContent = datos.firstName + " " + datos.lastName;
    fotoUsuario.src = datos.image;
    fotoUsuario.alt = nombreUsuario.textContent;
}
