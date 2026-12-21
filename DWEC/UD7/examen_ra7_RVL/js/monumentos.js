// UD7 · Entregable 3 - Envío de datos a la API mediante POST (JSON y FormData)
let btnBuscar = document.querySelector("#btnBuscar");
let categoria = document.querySelector("#categoria");
let cargaBusqueda = document.querySelector("#cargaBusqueda");
let mensajeBusqueda = document.querySelector("#mensajeBusqueda");
let total = document.querySelector("#total");
let resultados = document.querySelector("#resultados");

let categoriaSeleccionada = categoria.value;

btnBuscar.addEventListener("click", buscarCategoria);

const url = "http://127.0.0.1:3000/monumentos?categoria="
const cabeceras = {
  Accept: "application/json",
};

async function buscarCategoria(event) {
  let url_completa = url+categoriaSeleccionada;
  event.preventDefault();
  try {
    const response = await fetch(url_completa, {
      method: "GET",
      headers: cabeceras,
    });
    const data = await response.json();
    if (!response.ok) {
      throw new Error("HTTP: " + response.status + " - " + data.error);
    }
    mostrar(data);
  } catch (error) {
    console.error(error.message);
  }
}

function mostrar(data){
  for (const monumento of data) {
    total.textContent = "Total:" + data.lenght;

    const tarjeta = document.createElement("article");
    tarjeta.classList.add("tarjeta");

    const imagen = document.createElement("img");
    imagen.src = monumento.imagen;
    imagen.alt = monumento.nombre;

    const div = document.createElement("div");
    div.classList.add("tarjeta-cuerpo");
    
    const nombre = document.createElement("h3");
    nombre.textContent = monumento.nombre;

    div.append(nombre);
    tarjeta.append(imagen);
    tarjeta.append(div);
    resultados.append(tarjeta);
  }
}
