# Ticket Logger

Aplicación web con Spring Boot y Thymeleaf para gestionar comunidades autónomas y provincias. Utiliza MariaDB.

## Puesta en marcha

Necesitas Java 21 y Docker con Compose. Ejecuta estos comandos desde la raíz del proyecto:

```bash
cp .env.example .env
docker compose up -d db
./mvnw spring-boot:run
```

Cuando MariaDB esté disponible y la aplicación arranque, abre [Ticket Logger](http://localhost:8080). Spring Boot cargará el esquema y los datos de ejemplo. Puedes ajustar la conexión a MariaDB en el archivo local `.env`.

Con MariaDB en marcha, ejecuta las pruebas con `./mvnw test`.

## Taller de autenticación en memoria

Arranca el proyecto con `./mvnw spring-boot:run -Dspring-boot.run.profiles=memory`.
Este perfil de demostración escucha en `127.0.0.1`. Usa `user`, `admin` o `manager` con
la contraseña `password`. MariaDB sigue sirviendo los datos de regiones y provincias.
La edición de perfil pertenece al modo con usuarios persistentes.

Con `manager` puedes abrir comunidades y provincias. Con `admin` puedes eliminar regiones.
Con `user`, abre `/regions` para comprobar el 403 y `/url-inventada` para comprobar el 404.
Al volver a arrancar sin el perfil `memory`, el formulario pide el correo de una cuenta de MariaDB.

## Inicio de sesión con GitHub

Registra una OAuth App con página principal `http://localhost:8080` y URL de retorno
`http://localhost:8080/login/oauth2/code/github`. [Documentación de GitHub](https://docs.github.com/en/apps/oauth-apps/building-oauth-apps/creating-an-oauth-app)

Añade estas propiedades al archivo local `.env` y sustituye los valores de ejemplo por el ID y el secreto de la OAuth App.

```properties
spring.profiles.active=github
GITHUB_CLIENT_ID=TU_CLIENT_ID
GITHUB_CLIENT_SECRET=TU_CLIENT_SECRET
```

Consulta el campo numérico `id` de la cuenta en `https://api.github.com/users/TU_LOGIN`. Vincúlalo con el correo de un usuario local activo. El inicio de sesión usa los roles que ese usuario ya tiene en Ticket Logger. [Identificación de usuarios en GitHub](https://docs.github.com/en/apps/oauth-apps/building-oauth-apps/best-practices-for-creating-an-oauth-app#use-the-durable-unique-id-to-store-the-user)

```sql
UPDATE users SET github_id = 12345678 WHERE email = 'jdoe@app.local';
```

Sustituye el ID y el correo del ejemplo antes de ejecutar la consulta. Sin el perfil `github`, la aplicación ofrece el inicio de sesión con correo y contraseña de MariaDB.

## Recuperación de contraseña

Configura estas variables en el archivo local `.env`. Gmail requiere verificación en dos pasos para generar
una contraseña de aplicación. [Contraseñas de aplicación de Google](https://support.google.com/accounts/answer/185833?hl=es)

```properties
APP_PUBLIC_BASE_URL=http://localhost:8080
SPRING_MAIL_HOST=smtp.gmail.com
SPRING_MAIL_PORT=587
SPRING_MAIL_USERNAME=tuusuario@gmail.com
SPRING_MAIL_FROM=Ticket Logger <tuusuario@gmail.com>
SPRING_MAIL_PASSWORD=TU_CONTRASEÑA_DE_APLICACIÓN
```

En un despliegue, usa la URL pública HTTPS en `APP_PUBLIC_BASE_URL`. Solicita el enlace desde
**¿Olvidaste tu contraseña?** con el correo de una cuenta activa a la que tengas acceso. El enlace
caduca a los 45 minutos y se puede usar una sola vez. Sin configuración SMTP, la aplicación arranca
y el formulario devuelve la confirmación genérica.
