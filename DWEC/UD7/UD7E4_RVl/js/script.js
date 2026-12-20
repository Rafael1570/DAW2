// UD7E4 - Andalucía Interactiva.
// Desarrolla aquí el código JavaScript del entregable.
//Pregunta lo que necesites, pero no lo realices con la IA
const API = "http://127.0.0.1:3000";
const formLogin = document.getElementById("formLogin");
const acceso = document.getElementById("acceso");
const portal = document.getElementById("portal");
const usuario = document.getElementById("usuario");
const nombreUsuario = document.getElementById("nombreUsuario");
const fotoUsuario = document.getElementById("fotoUsuario");
const mensajeLogin = document.getElementById("mensajeLogin");
const cargaLogin = document.getElementById("cargaLogin");

formLogin.addEventListener("submit", iniciarSesion);

async function iniciarSesion(evento) {
    evento.preventDefault();

    const email = document.querySelector("#email").value.trim();   // ← .value, no .ariaValueMax
    const password = document.querySelector("#password").value;
    mensajeLogin.textContent = "";
    mensajeLogin.classList.remove("error");

    cargaLogin.hidden = false;                                      // ← mostrar "cargando..."
    try {
        const respuesta = await fetch(API + "/login", {
            method: "POST",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ email: email, password: password })
        });

        if (!respuesta.ok) {
            mensajeLogin.textContent = "Correo o contraseña incorrectos";
            mensajeLogin.classList.add("error");
            return;
        }

        const datos = await respuesta.json();
        console.log(datos);

        acceso.hidden = true;
        portal.hidden = false;
        usuario.hidden = false;
        nombreUsuario.textContent = datos.nombre;
        fotoUsuario.src = datos.foto;
        fotoUsuario.alt = datos.nombre;
    } catch (error) {
        mensajeLogin.textContent = "No se puede conectar con el servidor";
        mensajeLogin.classList.add("error");
    } finally {
        cargaLogin.hidden = true;
    }
}