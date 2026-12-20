# Práctica UD7 · Tienda Online
## Peticiones asíncronas GET y POST (simulacro de examen)

Usa la API pública **DummyJSON** (`https://dummyjson.com`). No hace falta instalar ni arrancar nada.
Los archivos `index.html` y `css/estilos.css` están completos: **no los modifiques**. Trabaja solo en `js/script.js`.

Para simular un servidor lento, añade `delay=1500` a la URL de todas las peticiones. Así verás el indicador de carga
(por ejemplo, `https://dummyjson.com/auth/login?delay=1500`).

---

### 1. Inicio de sesión (POST)
Gestiona el `submit` de `#formLogin`, evita la recarga y recoge el usuario (`#username`, sin espacios sobrantes) y la contraseña (`#password`).

Envía una petición **POST** a `https://dummyjson.com/auth/login` con un cuerpo JSON que tenga las propiedades `username` y `password`,
con las cabeceras `Accept: application/json` y `Content-Type: application/json`.

Credenciales de prueba: **usuario `emilys`** · **contraseña `emilyspass`**

Si la respuesta es correcta, conviértela a objeto y muéstrala en consola. Después:
- Oculta `#acceso`.
- Muestra `#portal` y `#usuario`.
- Muestra en `#nombreUsuario` el **nombre y apellido** (`firstName` + `lastName`) y en `#fotoUsuario` la imagen (`image`).

Si es incorrecta: mantén el formulario y muestra en `#mensajeLogin` **el mensaje que devuelve la API**
(viene en la propiedad `message` del JSON de error), con la clase `error`.

### 2. Productos por categoría (GET)
Gestiona el `submit` de `#formCategoria`, evita la recarga y recoge el valor de `#categoria`.

URL: `"https://dummyjson.com/products/category/" + categoria + "?delay=1500"`

Fíjate en que la categoría va **en la ruta**, no como parámetro `?clave=valor`.

Haz la petición GET indicando el método y `Accept: application/json`.
**Atención:** la API no devuelve directamente un array, sino un objeto `{ products: [...], total, skip, limit }`.
Muéstralo en consola, localiza el array y pinta las tarjetas en `#resultadosCategoria` y el número en `#totalCategoria`.
Borra antes las tarjetas anteriores. Si no hay resultados, avisa en `#mensajeCategoria`.

### 3. Búsqueda por nombre (GET)
Gestiona el `submit` de `#formBusqueda` y recoge el texto de `#textoBusqueda` sin espacios sobrantes.

URL: `"https://dummyjson.com/products/search?q=" + encodeURIComponent(texto) + "&delay=1500"`

Fíjate en que el segundo parámetro va con `&`, no con `?`.

Pinta los resultados en `#resultadosBusqueda` y las coincidencias en `#totalBusqueda`.
Si no hay coincidencias (prueba con `xyzxyz`), avisa en `#mensajeBusqueda`.
Esta búsqueda no debe tocar la categoría seleccionada ni sus resultados, y al revés.

### 4. Tarjetas
Crea las tarjetas **con métodos del DOM** (`createElement`, `textContent`, `appendChild`, `classList`...) y **sin `innerHTML`**,
siguiendo la estructura comentada al final de `index.html`.
Usa **una sola función** para los dos apartados. El precio se muestra con el símbolo € detrás.

### 5. Carga y errores
- Muestra el indicador (`#cargaLogin`, `#cargaCategoria`, `#cargaBusqueda`) antes de cada petición y ocúltalo al terminar, **haya ido bien o mal**.
- Usa `try...catch` para los errores de conexión y comprueba `response.ok` para los errores HTTP.
- Para simular la caída del servidor, **desconecta el WiFi** o cambia la URL por `https://dummyjsonnn.com` y comprueba que sale el mensaje de error de conexión.

### 6. Cerrar sesión
Gestiona el `click` de `#cerrarSesion` (sin petición al servidor):
- Oculta `#portal` y `#usuario` y muestra `#acceso`.
- Borra el nombre y la foto del usuario.
- Haz `reset()` de los tres formularios. El select debe volver a su primera opción sin perder opciones.
- Borra los mensajes (también la clase `error`), los contadores y las tarjetas de los dos apartados.

---

### Comprueba
- [ ] Login correcto, login incorrecto (mensaje de la API) y sin conexión.
- [ ] Categoría: se pintan las tarjetas y el total, y al cambiar de categoría se borran las anteriores.
- [ ] Búsqueda parcial (`phone`), con espacios (`red lipstick`) y sin resultados (`xyzxyz`).
- [ ] Los dos apartados son independientes.
- [ ] Los indicadores de carga aparecen y desaparecen siempre.
- [ ] Cerrar sesión deja todo como al principio.
- [ ] Ningún `innerHTML` en todo el código.
