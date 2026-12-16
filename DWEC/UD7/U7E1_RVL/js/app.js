let data;
let div_resultado = document.querySelector("#resultado");
let contador = document.querySelector("#contador");
async function cargarDatos() {
  try {
    const response = await fetch("https://pokeapi.co/api/v2/pokemon");
    if (!response.ok) {
      throw new Error("HTTP: " + response.status);
    }
    data = await response.json();
    contador.textContent = `Total de Pokémon: ${data.count}`;
    for (const dato of data.results) {
      let parrafo = document.createElement("p");
      parrafo.classList.add("alert", "alert-success");
      parrafo.textContent = dato.name;
      div_resultado.appendChild(parrafo);
    }
  } catch (error) {
    console.error(error.message);
  }
}
cargarDatos();
