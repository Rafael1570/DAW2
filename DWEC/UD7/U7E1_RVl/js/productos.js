// 1. Buscamos los elementos del HTML
let botonCargar = document.querySelector("#cargar");
let botonLimpiar = document.querySelector("#limpiar");
let mensajes = document.querySelector("#mensaje");
let cuerpoTabla = document.querySelector("#productos");
let numeroCarga = 0;

// 2. Eventos de los botones
botonCargar.addEventListener("click", cargarProductos);
botonLimpiar.addEventListener("click", limpiarProductos);

// 3. Pedimos los productos
async function cargarProductos() {
    limpiarProductos();
    let carga = numeroCarga;
    mensajes.className = "cargando";
    mensajes.textContent = "Cargando productos...";

    try {
        let response = await fetch("https://fakestoreapi.com/products");
        if (!response.ok) {
            throw new Error("HTTP " + response.status);
        }

        let productos = await response.json();
        console.log(productos);

        // Si hemos limpiado la tabla o pedido otra carga, ignoramos la anterior.
        if (carga !== numeroCarga) return;

        // 4. Creamos una fila por producto
        for (let producto of productos) {
            let fila = document.createElement("tr");

            let id = document.createElement("td");
            id.textContent = producto.id;
            fila.appendChild(id);

            let titulo = document.createElement("td");
            titulo.textContent = producto.title;
            fila.appendChild(titulo);

            let descripcion = document.createElement("td");
            descripcion.textContent = producto.description;
            fila.appendChild(descripcion);

            let precio = document.createElement("td");
            precio.textContent = producto.price;
            fila.appendChild(precio);

            let categoria = document.createElement("td");
            categoria.textContent = producto.category;
            fila.appendChild(categoria);

            let celdaImagen = document.createElement("td");
            let imagen = document.createElement("img");
            imagen.src = producto.image;
            imagen.alt = producto.title;
            celdaImagen.appendChild(imagen);
            fila.appendChild(celdaImagen);

            cuerpoTabla.appendChild(fila);
        }

        // 5. Mostramos el resultado
        mensajes.className = "exito";
        mensajes.textContent = "Productos cargados correctamente: " + productos.length;
    } catch (error) {
        if (carga !== numeroCarga) return;
        mensajes.className = "error";
        mensajes.textContent = "No se han podido cargar los productos. " + error.message;
    }
}

// 6. Limpiamos la tabla y el mensaje
function limpiarProductos() {
    cuerpoTabla.replaceChildren();
}
