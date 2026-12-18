const ruta_base="http://127.0.0.1:3000/monumentos";
async function cargarDatos() {
  try {
    const response = await fetch(ruta_base,
        {
            headers: {
                "Accept": "application/json"
            }
        }
    );
    if (!response.ok) {
      throw new Error("HTTP: " + response.status);
    }
    data = await response.json();
    mostrar_datos(data);
  } catch (error) {
    console.error(error.message);
  }
}
function mostrar_datos(datos){
    for (const dato of datos) {
        console.log(dato);   
    }
}
cargarDatos();
