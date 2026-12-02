// 1. Buscar en el HTML los elementos que vamos a usar.
// El script usa defer, así que estos elementos ya existen cuando se ejecuta.
// querySelectorAll devuelve todos los <li> que son hijos directos de #listaVideojuegos.
// La colección es estática: si luego añadimos un <li>, no aparece en elementos_lista.
let elementos_lista = document.querySelectorAll("#listaVideojuegos>li");
// Guardamos también el <ul> para poder añadirle los juegos que creemos más adelante.
let lista=document.querySelector("#listaVideojuegos");
// querySelector devuelve el primer elemento que coincide con el selector.
// El símbolo # indica que buscamos por id, tanto la imagen como el botón.
let imagen=document.querySelector("#vistaJuego");
let b_limpiar=document.querySelector("#btnLimpiar");
let b_carrito = document.querySelector("#btnCarrito");


// 2. Asociar cada evento con la función que debe responder.
// Al hacer clic en «Limpiar seleccionados», el navegador ejecuta eliminar.
b_limpiar.addEventListener("click", eliminar);
// Al hacer clic en «Añadir al carrito», el navegador ejecuta duplicar.
b_carrito.addEventListener("click", duplicar);
// Recorre los juegos y le indica al navegador qué función ejecutar en cada evento.
// Se pasa el nombre de la función, sin paréntesis, para que se ejecute cuando ocurra el evento.
for (const elemento of elementos_lista) {
    elemento.addEventListener("click", alternar); // Clic en el juego.
    elemento.addEventListener("mouseover", poner_clase); // El puntero entra.
    elemento.addEventListener("mouseout", quitar_clase); // El puntero sale.
}

// 3. Responder a los eventos de cada juego.
// Marca o desmarca un juego cada vez que se hace clic sobre él.
function alternar(e){
    // e contiene los datos del evento. e.currentTarget es el <li> donde registramos el evento.
    // classList permite modificar las clases CSS del <li>. Al quitar hover desaparece el azul.
    e.currentTarget.classList.remove("hover");
    // toggle añade seleccionado en el primer clic y lo quita en el siguiente.
    // El CSS pinta de verde el juego cuando tiene esa clase.
    e.currentTarget.classList.toggle("seleccionado");
}

// Resalta el juego y muestra su portada cuando el puntero entra.
function poner_clase(e){
    // El CSS pinta de azul el <li> cuando tiene la clase hover.
    e.currentTarget.classList.add("hover");
    // Lee el nombre del archivo guardado en el atributo data-cover del <li>.
    let nombre_imagen=e.currentTarget.getAttribute("data-cover");
    // Si data-cover vale "zelda.jpg", la ruta resultante es "img/zelda.jpg".
    let ruta="img/"+nombre_imagen;
    // Cambiar el atributo src hace que el navegador cargue esa portada en la vista previa.
    imagen.setAttribute("src",ruta);
}

// Cuando el puntero sale, quita el color azul del juego. La última portada sigue visible.
function quitar_clase(e){
    e.currentTarget.classList.remove("hover");
}

// 4. Responder a los botones.
// Elimina de la página los juegos marcados al pulsar «Limpiar seleccionados».
function eliminar(e){
    // El punto indica que buscamos por clase. Hacemos la consulta en cada clic
    // para encontrar los juegos marcados en ese momento, incluidas las copias.
    let seleccionados = document.querySelectorAll(".seleccionado");
    for (const elemento of seleccionados) {
        // remove() retira el <li> de la página.
        elemento.remove();
    }

    // elementos_lista conserva las referencias a los <li> que encontró al cargar la página.
    // contains comprueba si cada <li> tiene la clase seleccionado.
    // Este segundo bucle es redundante: el primero ya quitó los juegos seleccionados.
    // Si el <li> ya está fuera del HTML, volver a llamar a remove() no tiene efecto.
    for (const elemento of elementos_lista) {
        if(elemento.classList.contains("seleccionado")){
            elemento.remove();
        }
    }
}
// Crea una copia de cada juego marcado y la añade al final de la misma lista.
function duplicar(e){
    // Guardamos los seleccionados antes de empezar a desmarcarlos.
    // Aunque quitemos la clase durante el bucle, esta colección mantiene los mismos elementos.
    let seleccionados = document.querySelectorAll(".seleccionado");
    for (const elemento of seleccionados) {
        // Quita la selección del original. El juego sigue en la lista.
        elemento.classList.remove("seleccionado");
        // createElement crea un <li> vacío. Todavía no se muestra en la página.
        let nuevo = document.createElement("li");
        // Copiamos el nombre visible con textContent y el nombre de la portada con data-cover.
        nuevo.textContent=elemento.textContent;
        nuevo.setAttribute("data-cover",elemento.getAttribute("data-cover"));
        // Cada copia es un elemento nuevo. Le registramos los mismos eventos
        // para que también se pueda seleccionar y mostrar su portada.
        nuevo.addEventListener("click", alternar); // Clic en el juego.
        nuevo.addEventListener("mouseover", poner_clase); // El puntero entra.
        nuevo.addEventListener("mouseout", quitar_clase); // El puntero sale.
        // append inserta el <li> al final del <ul>. Ahora aparece en la página.
        lista.append(nuevo);
    }
}
