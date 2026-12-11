let botones=document.querySelectorAll(".btn-carrito");
let imagen_vista=document.querySelector("#imagen-vista");
let titulo = document.querySelector("#vista-previa>h2")
for (const boton of botones) {
    boton.addEventListener("click", cambia);
}

function cambia(e){
    let boton = e.currentTarget;
    // let padre = boton.parentElement;
    let padre = boton.closest(".tarjeta");

    let nombre_juego = padre.querySelector("h3").textContent;
    let imagen = padre.querySelector("img");
    let ruta = imagen.getAttribute("src");
    titulo.textContent = nombre_juego;
    imagen_vista.setAttribute("src", ruta);
}