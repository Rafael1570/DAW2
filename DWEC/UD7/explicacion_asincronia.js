// // console.log(">Inicio");
// // setTimeout(mostrarMensaje, 2000);//Ejecuta tras dos segundos
// // console.log(">Fin");

// // function mostrarMensaje() {
// //     console.log("Mensaje recibido");
// // }

// async function cargarDatos() {
//   const response = await fetch("https://jsonplaceholder.typicode.com/users");
//   const datos = await response.json();
//   for (const dato of datos) {
//     console.log(dato);
//   }
// }
// cargarDatos();

let data;
let div_resultado = document.querySelector("#resultado");
async function cargarDatos() {
  try {
    const response = await fetch("https://jsonplaceholder.typicode.com/users");
    if (!response.ok) {
      throw new Error("HTTP: " + response.status);
    }
    data = await response.json();
    for (const dato of data) {
      let parrafo = document.createElement("p");
      parrafo.textContent = dato.name;
      div_resultado.appendChild(parrafo);
    }
  } catch (error) {
    console.error(error.message);
  }
}
cargarDatos();
