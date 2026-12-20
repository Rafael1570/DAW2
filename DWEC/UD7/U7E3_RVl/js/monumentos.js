// UD7 · Entregable 3 - Envío de datos a la API mediante POST (JSON y FormData)
let formularioJSON = document.querySelector("#formularioJSON");
let formularioFormData = document.querySelector("#formularioFormData");
let estadoJSON = document.querySelector("#estadoJSON");
let estadoFormData = document.querySelector("#estadoFormData");
const url = "http://127.0.0.1:3000/monumentos";

formularioJSON.addEventListener("submit", enviarJSON);
formularioFormData.addEventListener("submit", enviarFormData);

// Formulario 1: alta sin imagen enviando JSON
function enviarJSON(event) {
  event.preventDefault(); // eliminamos el envío por defecto
  const monumento = {
    nombre: formularioJSON.elements.nombre.value, // la clave tiene que coincidir con lo que espera la API
    provincia: formularioJSON.elements.provincia.value,
    localidad: formularioJSON.elements.localidad.value,
    categoria: formularioJSON.elements.categoria.value,
    epoca: formularioJSON.elements.epoca.value,
    descripcion: formularioJSON.elements.descripcion.value,
    duracion: parseInt(formularioJSON.elements.duracion.value), // value siempre devuelve una cadena
  };
  console.log(monumento);

  const cabeceras = {
    Accept: "application/json",
    "Content-Type": "application/json",
  };
  enviarMonumento(formularioJSON, estadoJSON, cabeceras, JSON.stringify(monumento));
}

// Formulario 2: alta con imagen enviando FormData
function enviarFormData(event) {
  event.preventDefault(); // eliminamos el envío por defecto
  const datos = new FormData(formularioFormData);

  // No ponemos Content-Type, el navegador genera el multipart/form-data
  const cabeceras = {
    Accept: "application/json",
  };
  enviarMonumento(formularioFormData, estadoFormData, cabeceras, datos);
}

// Función común que hace el POST para los dos formularios
async function enviarMonumento(formulario, estado, cabeceras, cuerpo) {
  let boton = formulario.querySelector("button");
  estado.textContent = "Cargando...";
  boton.setAttribute("disabled", "");

  try {
    const response = await fetch(url, {
      method: "POST",
      headers: cabeceras,
      body: cuerpo,
    });
    let data = await response.json();

    if (!response.ok) {
      throw new Error("HTTP: " + response.status + " - " + data.error);
    }

    console.log(data);
    estado.textContent = "Monumento registrado correctamente";
    // limpiamos los campos del formulario
    for (const campo of formulario.elements) {
      campo.value = "";
    }
  } catch (error) {
    estado.textContent = "Error: " + error.message;
  }
  boton.removeAttribute("disabled");
}
