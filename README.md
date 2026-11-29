Instalación: Asegúrate de tener instalado MySQL 8 (o MariaDB/XAMPP) en tu computadora.   
Variable de entorno: Define la variable de entorno DB_PASSWORD con tu contraseña de MySQL antes de arrancar (por ejemplo, en PowerShell: $env:DB_PASSWORD="tu_clave"). Si tu usuario root no tiene contraseña, puedes dejarla vacía.
Ejecución: Ejecuta el proyecto mediante la terminal utilizando el comando del Maven Wrapper:   Bash.\mvnw.cmd spring-boot:run

Cuentas de acceso: la web usa Spring Security con dos cuentas de demostración, trabajador (rol TRABAJADOR) y admin (rol ADMIN). Las claves no se guardan en el repositorio: se leen de variables de entorno y se cifran con BCrypt al iniciar. Antes de arrancar, en PowerShell:

    $env:TRABAJADOR_PASSWORD="clave_del_trabajador"
    $env:ADMIN_PASSWORD="clave_del_admin"

Si falta alguna de las dos, la aplicación no inicia y lo indica en la consola.

Permisos por rol:

| Acción | Visitante | Trabajador | Administrador |
|---|---|---|---|
| Ver la carta y registrar una reserva (`/`, `POST /reservas/registrar`) | Sí | Sí | Sí |
| Ver reservas y clientes frecuentes, atender o cancelar reservas (`/reservas/**`) | No | Sí | Sí |
| Crear, editar y eliminar platos (`/productos/**`) | No | No | Sí |
| Consultar la API y gestionar reservas (`GET /api/**`, `/api/reservas/**`) | No | Sí | Sí |
| Modificar platos y categorías en la API (`POST`, `PUT`, `PATCH`, `DELETE` en `/api/**`) | No | No | Sí |

El login se envía por `POST /login` con los campos `usuario` y `clave`; la salida es `POST /logout`. Ambos formularios llevan el token CSRF que agrega Thymeleaf con `th:action`. Sin sesión, una página protegida redirige a `/login` y la API responde 401; con un rol insuficiente la respuesta es 403.
