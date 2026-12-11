// Primera parte. Resaltar una tarjeta al pasar el ratón.
let tarjetas = document.querySelectorAll(".tarjeta");
for (const tarjeta of tarjetas) {
    // La misma función se ejecuta al entrar y al salir de la tarjeta.
    tarjeta.addEventListener("mouseenter", resaltar);
    tarjeta.addEventListener("mouseleave", resaltar);
}

function resaltar(e) {
    // currentTarget es la tarjeta a la que se le asignaron los eventos.
    // La clase resaltada se añade al entrar y se quita al salir.
    if (e.currentTarget.classList.contains("resaltada")) {
        e.currentTarget.classList.remove("resaltada");
    }else {
        e.currentTarget.classList.add("resaltada");
    }
}
// Segunda parte. Añadir un videojuego al carrito.
const botonesCarrito = document.querySelectorAll(".btn-carrito");

for (const boton of botonesCarrito) {
    boton.addEventListener("click", añadirCarrito);
}

function añadirCarrito(event) {
    // dataset lee los atributos data-nombre y data-imagen del botón pulsado.
    const boton = event.currentTarget;
    const nombre = boton.dataset.nombre;
    const imagen = boton.dataset.imagen;

    // Actualiza la vista previa con el último videojuego añadido.
    document.querySelector("#imagen-vista").src = imagen;
    document.querySelector("#nombre-vista").textContent = nombre;

    // Crea una entrada en el carrito y cuenta los li después de añadirla.
    const li = document.createElement("li");
    li.textContent = nombre;
    document.querySelector("#lista-carrito").append(li);

    document.querySelector("#contador").textContent = document.querySelectorAll("#lista-carrito li").length;
}

// Tercera parte. Quitar el videojuego sobre el que se hace clic.
const listaCarrito = document.querySelector("#lista-carrito");
// Los clics de los li llegan al ul, incluidos los de elementos añadidos después.
listaCarrito.addEventListener("click", eliminarProducto);

function eliminarProducto(event) {
    // target indica dónde empezó el clic. closest encuentra el li pulsado,
    // incluso si se pulsa un elemento dentro de él.
    const li = event.target.closest("li");
    if (!li) {
        // Un clic en el espacio vacío de la lista no elimina nada.
        return;
    }

    // Quita solo ese li y vuelve a contar los que quedan.
    // La vista previa sigue mostrando el último videojuego añadido.
    li.remove();
    document.querySelector("#contador").textContent = listaCarrito.querySelectorAll("li").length;
}

// Cuarta parte. Vaciar el carrito y restaurar la vista previa.
document.querySelector("#btn-vaciar").addEventListener("click", vaciarCarrito);

function vaciarCarrito() {
    // Sin argumentos, replaceChildren vacía el ul aunque ya esté vacío.
    listaCarrito.replaceChildren();
    document.querySelector("#contador").textContent = 0;

    // dataset.inicial recupera la ruta del logotipo guardada en data-inicial.
    const imagenVista = document.querySelector("#imagen-vista");
    imagenVista.src = imagenVista.dataset.inicial;
    document.querySelector("#nombre-vista").textContent = "Añade un videojuego al carrito";
}
