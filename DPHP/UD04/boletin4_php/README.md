# Boletín 4 PHP (Symfony 8.2)

Ejemplo de Symfony con un controlador (`HomeController`) que pasa una lista de
productos a una plantilla Twig, y una macro (`revisionStock`) que muestra
"Agotado" cuando el stock es 0.

Archivos importantes:

- `src/Controller/HomeController.php`: ruta `/home` y datos de los productos.
- `templates/home/index.html.twig`: la tabla.
- `templates/macros/macros.html.twig`: la macro `revisionStock`.

## Requisitos

- **PHP 8.4 o superior** (Symfony 8.2 no funciona con PHP 8.3).
  Compruébalo con `php -v`.
- Composer (solo si borras la carpeta `vendor/`; ya viene incluida).
- Opcional: Symfony CLI.

No hace falta base de datos: el proyecto no usa entidades.

## Abrir en PhpStorm

1. Descomprime el zip.
2. PhpStorm > **File > Open** y elige la carpeta `boletin4_php`
   (la que tiene `composer.json`).
3. Si pregunta, marca **Trust Project**.
4. **Settings > PHP**: en *CLI Interpreter* elige tu PHP 8.4
   (por ejemplo `C:\php\php.exe` o el de XAMPP/Laragon si es 8.4).
   En *PHP language level* pon 8.4.
5. Si PhpStorm ofrece activar el plugin de Symfony, acepta.

## Ejecutar

### Opción A: botón Run de PhpStorm

Arriba a la derecha elige **Servidor Symfony (localhost:8000)** y pulsa ▶.
Luego abre <http://localhost:8000/home>.

### Opción B: terminal de PhpStorm

```bash
php -S localhost:8000 -t public
```

o, con Symfony CLI:

```bash
symfony server:start
```

Abre <http://localhost:8000/home>.

En la raíz (`/`) no hay ninguna ruta, así que verás la página de bienvenida
de Symfony o un 404. La página del ejercicio es `/home`.

## Si algo falla

- **Error de versión de PHP / "Composer detected issues in your platform"**:
  tu PHP es anterior a 8.4. Instala 8.4 y selecciónalo en Settings > PHP.
- **Errores raros de caché**: borra la carpeta `var/` y recarga
  (Symfony la vuelve a crear).
- **Falta `vendor/`**: ejecuta `composer install`.
