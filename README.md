# El Huarique de Luis

Aplicación Spring Boot del restaurante. Desde la carta, un visitante puede reservar una mesa. El trabajador atiende las reservas y el administrador también mantiene los platos destacados. Las vistas Thymeleaf y la API REST comparten los mismos registros de MySQL.

## Ejecutar el proyecto

Usa Java 21 y MySQL 8. Ejecuta los comandos desde la carpeta de `pom.xml`. Por defecto, la aplicación conecta con `huarique_db` en el puerto 3306 como `root`. Si la base aún no existe, la cuenta necesita permiso para crearla. Puedes indicar otro usuario mediante `SPRING_DATASOURCE_USERNAME`.

En PowerShell, configura las credenciales en la misma ventana desde la que vas a arrancar. El siguiente ejemplo pide las claves sin mostrarlas y genera una clave de firma de 32 bytes.

```powershell
$env:DB_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'Clave de MySQL' -AsSecureString)).Password
$env:TRABAJADOR_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'Clave para trabajador' -AsSecureString)).Password
$env:ADMIN_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'Clave para admin' -AsSecureString)).Password
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
.\mvnw.cmd spring-boot:run
```

Abre [la web local](http://localhost:8080). Para reiniciar durante la demostración, vuelve a ejecutar solo el último comando en la misma ventana. Mantener la clave de firma permite seguir usando un JWT vigente después del reinicio. El proyecto carga sus datos de ejemplo según las comprobaciones de `DataLoader`; las sedes del formulario se consultan en la base existente.

## Permisos

| Acción | Visitante | Trabajador | Administrador |
|---|---|---|---|
| Consultar carta y reservar en la web | Sí | Sí | Sí |
| Ver clientes frecuentes y atender reservas | — | Sí | Sí |
| Crear, editar y eliminar platos destacados | — | — | Sí |
| Leer la API y gestionar reservas con Bearer | — | Sí | Sí |
| Modificar platos o categorías por API | — | — | Sí |

## Reproducir las pruebas

Ejecuta `.\mvnw.cmd test` para las pruebas automáticas o `.\mvnw.cmd package` para producir el JAR en `target/`. Las pruebas de Maven usan H2 en memoria con datos de demostración. La ejecución normal usa MySQL.

Para Postman, inicia la aplicación sobre una **base de demostración**. La colección crea, modifica y elimina registros. Importa [la colección](postman/Huarique-API.postman_collection.json), crea las variables de entorno locales `claveTrabajador` y `claveAdmin` con los valores que asignaste y ejecuta toda la colección desde el Runner. `baseUrl` vale `http://localhost:8080` por defecto. Los tokens viven durante esa ejecución. Las capturas de `postman/capturas` corresponden al avance 3.

Consulta la [explicación paso a paso de Junior y la integración final](GUIA_AVANCE_4.md) y el [reparto original](AVANCE_4.md).
