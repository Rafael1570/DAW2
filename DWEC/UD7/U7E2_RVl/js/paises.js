// Desarrolla aquí el código JavaScript de la actividad.
// Intenta hacerlo por tus medios, usando los apuntes de clase, pero no
//lo resuelvas con la IA.
let select = document.querySelector("#continente");
let boton = document.querySelector("#obtenerPaises");
let contenedor = document.querySelector("#paises");
boton.addEventListener("click", cargarPaises);
const ruta_base = "https://countries.dev/region/";
async function cargarPaises() {
  contenedor.replaceChildren();
  try {
    const response = await fetch(ruta_base + continente.value, {
      headers: {
        Accept: "application/json",
      },
    });
    if (!response.ok) {
      throw new Error("HTTP: " + response.status);
    }
    let data = await response.json();
    mostrar_datos(data);
  } catch (error) {
    console.error(error.message);
  }
}
function mostrar_datos(datos) {
  for (const pais of datos) {
    let col = document.createElement("div");
    let card = document.createElement("div");
    let img = document.createElement("img");
    let body = document.createElement("div");
    let h5 = document.createElement("h5");
    let p = document.createElement("p");

    col.classList.add("col-12", "col-md-6", "col-lg-4");
    card.classList.add("card", "h-100");
    img.classList.add("card-img-top");
    body.classList.add("card-body");
    h5.classList.add("card-title");
    p.classList.add("card-text");

    img.setAttribute("src", pais.flags.png);
    img.setAttribute("alt", "Bandera de " + pais.name);
    h5.textContent = pais.name;
    p.textContent = "Capital: " + pais.capital;

    body.append(h5, p);
    card.append(img, body);
    col.append(card);

    contenedor.append(col);
  }
}
cargarPaises();
