const formulario = document.querySelector("#publicacion");
const mensaje = document.querySelector("#mensaje");
formulario.addEventListener("submit", enviarFormulario);

async function enviarFormulario(event) {
    event.preventDefault(); // eliminamos el envío por defecto
    const datos = new FormData(formulario);
    const url = "https://jsonplaceholder.typicode.com/posts";

    try {
        const response = await fetch(url, {
            method: "POST",
              headers: {
                "Accept": "application/json",
               
            },
            body: datos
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