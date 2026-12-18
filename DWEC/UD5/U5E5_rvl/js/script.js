
const fecha = document.querySelector("#fecha");
const color = document.querySelector("#color");
const tamano = document.querySelector("#tamano");
const resultadoFecha = document.querySelector("#resultadoFecha");
const resultadoColor = document.querySelector("#resultadoColor");
const resultadoTamano = document.querySelector("#resultadoTamano");
const textoMuestra = document.querySelector("#textoMuestra");
const boton = document.querySelector("#abrirCalendario");

fecha.addEventListener("change", actualizarFecha);
color.addEventListener("input", actualizarColor);
tamano.addEventListener("input", actualizarTamano);
boton.addEventListener("click", abrirCalendario);

function actualizarFecha() {
    resultadoFecha.textContent = fecha.value || "Sin seleccionar";
}

function actualizarColor() {
    resultadoColor.textContent = color.value;
}

function actualizarTamano() {
    const pixeles = `${tamano.value} px`;
    resultadoTamano.textContent = pixeles;
    textoMuestra.style.fontSize = `${tamano.value}px`;
}

function abrirCalendario() {
    if (typeof fecha.showPicker === "function") {
        fecha.showPicker();
    } else {
        fecha.focus();
    }
}
