// ANDALUCÍA INTERACTIVA · MAÑANA · EQUIPO 3
// El HTML, CSS, datos.js y navegacion.js ya están preparados.
// Usad las etiquetas, clases y atributos indicados en estos comentarios.
// No modifiquéis los archivos de los demás equipos.
// Los eventos deben utilizar funciones manejadoras independientes.
// No se permite innerHTML, appendChild ni document.write.

// NOMBRES DE VARIABLES AL UNIR LOS OCHO ARCHIVOS
// Todos los <script> de index.html comparten el ámbito global.
// Si declaramos arriba del archivo "const contenedor" y otro equipo hace lo
// mismo, al integrar habrá un error: el identificador ya existe.
// REGLA: las variables declaradas FUERA de funciones llevarán el prefijo
// de este equipo (ga). Ejemplos: gaContenedor, gaLista, gaIndice.
// Las variables declaradas DENTRO de una función pueden llamarse tarjeta,
// imagen, boton, lista... aunque otro equipo use esos nombres en sus funciones.
// Conservad los nombres de las funciones que ya aparecen escritas abajo.
// No introduzcáis variables globales innecesarias.
// CONSEJO PARA ESTE EQUIPO: Si necesitáis recordar la posición actual entre eventos, usad una variable global propia del equipo, por ejemplo gaIndiceActual.
// ESTRUCTURA HTML Y CSS: Los botones de miniatura son <button class="thumb"> con <img> dentro y atributo data-indice. Solamente el botón actual tendrá "seleccionada". En #ga-principal cambiáis src y alt; no creáis una segunda imagen principal.
// COMPROBACIÓN: En los manejadores, nombres locales como boton o imagen son seguros si están declarados DENTRO de la función.

// EQUIPO 3 — GALERÍA INTERACTIVA
// HTML preparado: #ga-miniaturas, #ga-principal, #ga-titulo,
// #ga-descripcion, #ga-anterior y #ga-siguiente.
// Clase CSS para las miniaturas: thumb. Selección actual: seleccionada.

// PASO 1. Trabajad con los SEIS primeros monumentos del array.
// datos.js se ejecuta antes que este archivo y ya contiene el array monumentos.
// slice(0, 6) toma las posiciones 0 a 5 y deja intacto el catálogo original.
const gaPrimerosSeis = monumentos.slice(0, 6);
// PASO 2. Preparad una variable que indique qué imagen se está mostrando.
// Los índices empiezan en 0, así que el valor inicial representa el primer monumento.
let gaIndiceActual = 0;

// Buscamos por su id los elementos del HTML que cambiaremos al elegir una imagen.
const gaPrincipal = document.getElementById("ga-principal");
const gaTitulo = document.getElementById("ga-titulo");
const gaDescripcion = document.getElementById("ga-descripcion");
// PASO 3. Cread seis <button class="thumb">, cada uno con un <img>
//         dentro, e insertadlos en #ga-miniaturas. Las imágenes deben
//         llevar src y alt correspondientes al monumento.
//         Cada botón debe llevar el atributo "data-indice" con la posición
//         (0, 1, 2, 3, 4 o 5) de la miniatura que representa.
const gaMiniaturas = document.getElementById("ga-miniaturas");
// entries() entrega una pareja [posición, monumento] en cada vuelta del bucle.
for (const [indice, monumento] of gaPrimerosSeis.entries()) {
    const boton = document.createElement("button");
    boton.type = "button";
    boton.classList.add("thumb");
    // dataset.indice guarda el atributo data-indice para saber qué monumento abre el botón.
    boton.dataset.indice = indice;

    const imagen = document.createElement("img");
    // src indica dónde está la imagen y alt describe su contenido con el nombre del monumento.
    imagen.src = monumento.imagen;
    imagen.alt = monumento.nombre;
    boton.append(imagen);

    // PASO 4. Asociad el evento de cada miniatura y de los botones de navegación.
    // Pasamos pulsarMiniatura sin paréntesis para que se ejecute cuando se haga clic.
    boton.addEventListener("click", pulsarMiniatura);
    // El botón ya contiene su imagen. Ahora lo añadimos al contenedor visible.
    gaMiniaturas.append(boton);
}

document.getElementById("ga-anterior").addEventListener("click", galeriaAnterior);
document.getElementById("ga-siguiente").addEventListener("click", galeriaSiguiente);

function pulsarMiniatura(event) {
    // PASO 5. Averiguad qué miniatura se ha pulsado y cambiad el índice actual.
    //         Después, actualizad el contenido de la galería.
    // currentTarget es el botón donde registramos el evento, aunque el clic caiga en su <img>.
    // Los atributos data-* se leen como texto. Number convierte ese texto en un índice numérico.
    gaIndiceActual = Number(event.currentTarget.dataset.indice);
    actualizarGaleria();
}

function galeriaAnterior() {
    // PASO 6. Retroceded una posición; desde la primera se pasa a la última.
    //         Actualizad después la fotografía y la selección visual.
    const total = gaPrimerosSeis.length;
    // Sumamos total antes de calcular el resto (%) para evitar un índice negativo.
    // Con seis imágenes, retroceder desde 0 da (0 - 1 + 6) % 6 = 5.
    gaIndiceActual = (gaIndiceActual - 1 + total) % total;
    actualizarGaleria();
}

function galeriaSiguiente() {
    // PASO 7. Avanzad una posición; desde la última se pasa a la primera.
    //         Actualizad después la fotografía y la selección visual.
    // Con seis imágenes, avanzar desde 5 da (5 + 1) % 6 = 0 y vuelve a la primera.
    gaIndiceActual = (gaIndiceActual + 1) % gaPrimerosSeis.length;
    actualizarGaleria();
}

function actualizarGaleria() {
    // PASO 8. Modificad los atributos "src" y "alt" de #ga-principal;
    //         actualizad el texto de #ga-titulo y
    //         el texto con localidad y provincia.
    // Los tres manejadores llaman a esta función después de cambiar gaIndiceActual.
    // Buscamos ese monumento y reutilizamos los elementos que ya existen en la página.
    const monumento = gaPrimerosSeis[gaIndiceActual];
    gaPrincipal.src = monumento.imagen;
    gaPrincipal.alt = monumento.nombre;
    gaTitulo.textContent = monumento.nombre;
    gaDescripcion.textContent = monumento.localidad + " · " + monumento.provincia;

    // PASO 9. Marcad solo la miniatura correspondiente a la imagen actual.
    for (const boton of gaMiniaturas.children) {
        // toggle añade la clase si la comparación da true y la quita si da false.
        // El CSS dibuja un borde alrededor del único botón con la clase seleccionada.
        boton.classList.toggle("seleccionada", Number(boton.dataset.indice) === gaIndiceActual);
    }
}

// PASO 10. Mostrad inicialmente el primer monumento y marcad su miniatura.
// Una vez creadas las miniaturas, mostramos el monumento del índice 0 al cargar la página.
actualizarGaleria();

// COMPROBAD: miniaturas, anterior, siguiente y vuelta circular en ambos extremos.
