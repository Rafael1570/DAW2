const milista = document.querySelectorAll("#miLista li");
const ul = document.querySelector("#miLista");
let deseleccionar = document.querySelector("#deseleccionarTodos");
let eliminarSeleccionados = document.querySelector("#eliminarSeleccionados");
let imagen = document.querySelector("#imagenVista")
console.log(milista);
for (const objeto of milista) {
    objeto.addEventListener("click", seleccionador);
    objeto.addEventListener("mouseenter", sombrear);
    objeto.addEventListener("mouseleave", eliminarSombra);
    objeto.addEventListener("mouseenter", sombrear);
    objeto.addEventListener("dblclick", duplicar);
    objeto.addEventListener("click", eliminarSeleccionados);
}
function seleccionador(e){
    e.currentTarget.classList.remove("hover");
    if(e.currentTarget.classList.contains("seleccionado")){
        e.currentTarget.classList.remove("seleccionado")
    }else{
        e.currentTarget.classList.add("seleccionado");
    }
}

function sombrear(e){
   
    if(!e.currentTarget.classList.contains("seleccionado")){        
        e.currentTarget.classList.add("hover");
    }
        let nombre_imagen=e.currentTarget.getAttribute("data-imagen");
        let ruta="img/"+nombre_imagen;
        imagen.setAttribute("src", ruta);

        
}
function eliminarSombra(e){
    for (const objeto of milista) {
        if(!e.currentTarget.classList.contains("seleccionado")){
        e.currentTarget.classList.remove("hover");
        }
    }
}
function duplicar(e){

        let nuevo = document.createElement("li");
        nuevo.textContent=e.currentTarget.textContent;
        nuevo.setAttribute("data-imagen",e.currentTarget.getAttribute("data-imagen"));
        
        nuevo.addEventListener("click", seleccionador);
        nuevo.addEventListener("mouseenter", sombrear);
        nuevo.addEventListener("mouseleave", eliminarSombra);
        nuevo.addEventListener("mouseenter", sombrear);
        nuevo.addEventListener("dblclick", duplicar);
        nuevo.addEventListener("click", eliminarSeleccionados);

        ul.append(nuevo);

}
// deseleccionar.addEventListener("click", deseleccionarTodo);
// function deseleccionarTodo(e){
//     if(e.currentTarget.classList.contains("seleccionado")){
//         e.currentTarget.classList.remove(".seleccionado");
//     }
// }
// eliminarSeleccionados.addEventListener("click", eliminarSeleccionados);
// function eliminarSeleccionados(e){
//     if(e.currentTarget.classList.contains("seleccionado")){

//     }
// }
