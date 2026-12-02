# Práctica 2 · Formularios y sesiones

Proyecto Symfony 7.4 de la unidad 03. Requiere PHP 8.2 o superior y Composer.

Desde esta carpeta, ejecuta:

```sh
composer install
php -S localhost:8000 -t public
```

Abre http://localhost:8000 en el navegador.

| Usuario | Contraseña |
| --- | --- |
| admin | admin |
| user25 | 2025 |
| user56 | 2026 |

Desde el formulario de login puedes crear una cuenta nueva en `/registro`. Las cuentas registradas se guardan en `var/usuarios/` con un hash de la contraseña. El inicio de sesión dirige a `/home`. El botón **Cerrar sesión** invalida la sesión y vuelve a `/login`.
