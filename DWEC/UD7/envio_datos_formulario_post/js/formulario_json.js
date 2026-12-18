//La Api que usamos, enviemos lo que enviemos, si se envía de forma
// correcta, devuelve los mismos datos enviados y un id que le asigna
const formulario = document.querySelector("#publicacion");
const mensaje = document.querySelector("#mensaje");
formulario.addEventListener("submit", enviarFormulario);

async function enviarFormulario(event) {
    event.preventDefault(); // eliminamos el envío por defecto
    const cuerpo = {
        titulo: formulario.elements.titulo.value,   //la clave tiene que coincidir con lo que espera la API lo que 
        texto: formulario.elements.texto.value      // viene despues de elements con el name del html
    };

    const url = "https://jsonplaceholder.typicode.com/posts";

    try {
        const response = await fetch(url, {
            method: "POST",
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            },
            body: JSON.stringify(cuerpo)
        });

        if (!response.ok) {
            throw new Error("HTTP: " + response.status);
        }

        const creada = await response.json();
        mensaje.textContent = "ID: " + creada.id;
    } catch (error) {
        mensaje.textContent = "Error: " + error.message;
    }
}