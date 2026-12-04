//Creamos variables para cada fila de la tabla
let fila1 = document.querySelector("#fila-1");
let fila2 = document.querySelector("#fila-2");
let fila3 = document.querySelector("#fila-3");
let fila4 = document.querySelector("#fila-4");
let fila5 = document.querySelector("#fila-5");
let fila6 = document.querySelector("#fila-6");
let fila7 = document.querySelector("#fila-7");
let fila8 = document.querySelector("#fila-8");
let fila9 = document.querySelector("#fila-9");
//Añadimos los eventos.
fila1.addEventListener("mouseover", colorFila1);
fila2.addEventListener("mouseover", colorFila2);
fila3.addEventListener("mouseover", colorFila3);
fila4.addEventListener("mouseover", colorFila4);
fila5.addEventListener("mouseover", colorFila5);
fila6.addEventListener("mouseover", colorFila6);
fila7.addEventListener("mouseover", colorFila7);
fila8.addEventListener("mouseover", colorFila8);
fila9.addEventListener("mouseover", colorFila9);

function colorFila1() {
    fila1.style.backgroundColor = "red";
    fila1.addEventListener("mouseout", function() {
        fila1.style.backgroundColor = "";
    });
}
function colorFila2() {
    fila2.style.backgroundColor = "red";
    fila2.addEventListener("mouseout", function() {
        fila2.style.backgroundColor = "";
    });
}
function colorFila3() {
    fila3.style.backgroundColor = "red";
    fila3.addEventListener("mouseout", function() {
        fila3.style.backgroundColor = "";
    });
}
function colorFila4() {
    fila4.style.backgroundColor = "red";
    fila4.addEventListener("mouseout", function() {
        fila4.style.backgroundColor = "";
    });
}
function colorFila5() {
    fila5.style.backgroundColor = "red";
    fila5.addEventListener("mouseout", function() {
        fila5.style.backgroundColor = "";
    });
}
function colorFila6() {
    fila6.style.backgroundColor = "red";
    fila6.addEventListener("mouseout", function() {
        fila6.style.backgroundColor = "";
    });
}
function colorFila7() {
    fila7.style.backgroundColor = "red";
    fila7.addEventListener("mouseout", function() {
        fila7.style.backgroundColor = "";
    });
}
function colorFila8() {
    fila8.style.backgroundColor = "red";
    fila8.addEventListener("mouseout", function() {
        fila8.style.backgroundColor = "";
    });
}
function colorFila9() {
    fila9.style.backgroundColor = "red";
    fila9.addEventListener("mouseout", function() {
        fila9.style.backgroundColor = "";
    });
}
