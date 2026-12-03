let elementos = document.querySelectorAll("#listaPasos>li");
for(const elemento of elementos) {
    elemento.addEventListener("click", marcar);
}
function marcar(e){
    e.target.classList.toggle("done");
}
// Sin toggle
function marcar(e) {
    if (e.currentTarget.classList.contains("done")) {
        e.currentTarget.classList.remove("done");
    } else {
        e.currentTarget.classList.add("done");
    }
}

