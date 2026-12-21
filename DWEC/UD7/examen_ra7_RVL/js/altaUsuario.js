// Ejercicio 1. Escribe aquí tu código JavaScript.
let cargaAlta = document.querySelector("#cargaAlta");
let cargaBusqueda = document.querySelector("#cargaBusqueda");
let mensajeAlta = document.querySelector("#mensajeAlta");
let mensajeBusqueda = document.querySelector("#mensajeBusqueda");
let altaUsuario = document.querySelector("#formAltaUsuario");

const cabeceras = {
    Accept: "application/json",
  };

altaUsuario.addEventListener("submit", altaUser);
const ruta_base = "http://127.0.0.1:3000/usuarios"

async function altaUser(event) {
  event.preventDefault();
  

  let data = new FormData(altaUsuario);


  try {
    const respuesta = await fetch(ruta_base,{
      method: "POST",
      headers: cabeceras,
      body: data,
    });


   

    if (!respuesta.ok) {
      throw new Error("HTTP: " + respuesta.status + " - " + iniciado.error);
    }
    const iniciado = await respuesta.json();
    mensajeAlta.classList.remove("oculto");
    mensajeAlta.textContent("Alta del usuario "+ data.nombre +"correcta. ¡Bienvenido a Monumentos de Andalucía!")
  } catch (error) {
    console.error(error.message);
  }
}
