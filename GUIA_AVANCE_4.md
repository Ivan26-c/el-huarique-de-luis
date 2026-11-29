# Cómo explicar la parte de Junior y tu integración final

Puedes hacer la exposición con la misma pregunta que dio origen a la integración: **si una persona reserva en la página, ¿cómo comprueba el trabajador quién puede atenderla y dónde queda guardada?** La respuesta se ve en el navegador, en Postman y al reiniciar la aplicación.

## 1. Junior demuestra los permisos desde Postman

La colección empieza con cinco peticiones. Se ejecutan en orden porque las últimas necesitan los tokens obtenidos antes. Un token representa a quien acaba de identificarse.

| Petición | Qué envía Junior | Qué debe observar |
|---|---|---|
| Consultar reservas | GET `/api/reservas` sin credenciales | 401. Falta identificarse. |
| Identificar al trabajador | POST `/api/auth/token` con usuario y clave en JSON | 200 y un campo `access_token`. El script lo guarda como `jwtTrabajador`. |
| Volver a consultar reservas | El mismo GET acompañado de `Authorization: Bearer {{jwtTrabajador}}` | 200 y las reservas de la base. |
| Intentar crear una categoría | POST `/api/categorias` con el token del trabajador | 403. El servidor reconoció al trabajador, pero crear categorías requiere el rol administrador. |
| Identificar al administrador | POST `/api/auth/token` con sus credenciales | 200. Las carpetas posteriores heredan este Bearer para probar el CRUD. |

Para explicar la diferencia entre **401** y **403**, compara la primera petición con la cuarta. En la primera, el servidor desconoce al cliente. En la cuarta, ya sabe quién es y puede decidir que esa operación excede sus permisos. Al compartir capturas de Postman, oculta claves y tokens vigentes.

## 2. Tú explicas cómo se emite y verifica el JWT

1. **Entrada.** [TokenController](src/main/java/com/huarique/app/api/TokenController.java) recibe los campos `usuario` y `clave`. Delega la comprobación al administrador de autenticación de Spring. Este usa las mismas cuentas y el mismo verificador BCrypt que preparó Franco para la web.
2. **Emisión.** Si las credenciales coinciden, [JwtService](src/main/java/com/huarique/app/seguridad/JwtService.java) firma el token con la clave del servidor. El encabezado identifica el algoritmo. La carga lleva el usuario en `sub`, el emisor en `iss` y las fechas de emisión y vencimiento en `iat` y `exp`. La contraseña queda fuera del token. Su vigencia está configurada en 30 minutos.
3. **Siguiente petición.** [FiltroJwt](src/main/java/com/huarique/app/seguridad/FiltroJwt.java) lee el encabezado Bearer y verifica la firma, el emisor y el vencimiento. Una vez verificado el nombre, carga su rol desde las cuentas del servidor. Cambiar el contenido de un token invalida su firma.
4. **Autorización.** [SecurityConfig](src/main/java/com/huarique/app/config/SecurityConfig.java) decide si ese rol tiene permiso para el método y la ruta. Esto ocurre antes de llamar al controlador que lee o modifica los datos.

**Para la demostración:** inicia sesión en el navegador y abre `/api/reservas` escribiéndolo en la barra de direcciones. Debe dar 401 incluso con el panel abierto. La web identifica al usuario por su sesión. Postman necesita presentar el Bearer en cada llamada a la API. En las operaciones web, el token CSRF vincula el envío del formulario a la sesión. Ese token y el JWT cumplen funciones distintas.

## 3. Tú sigues una reserva desde la web hasta MySQL

1. Como visitante, abre **Reservas**, elige una sede de la lista y una fecha futura. La lista sale de las sedes registradas. En una base nueva se cargan Sede Castilla y Sede Ramón Castilla con las direcciones que ya figuran en la página. Para el ejemplo puedes usar los datos de demostración de Juan Garcia de la colección e indicar las 13:00.
2. Al confirmar, Thymeleaf envía los campos por POST a `/reservas/registrar`. [ReservaController](src/main/java/com/huarique/app/controller/ReservaController.java) recibe la reserva, comprueba los campos y aplica el `ReservaValidator` del avance 3. Si se envían nueve dígitos con un prefijo incorrecto o una hora fuera de atención, aparece un error. El servicio solo guarda los datos que pasan la validación.
3. [ReservaApiService](src/main/java/com/huarique/app/service/ReservaApiService.java) busca la sede por ID y guarda la reserva mediante el repositorio JPA. El estado inicial es **Pendiente**. La confirmación en pantalla utiliza la reserva que devolvió el servicio.
4. Entra como `trabajador`. Al pulsar **Confirmar** en el panel, JavaScript envía un POST con CSRF. El servidor comprueba el rol y el estado solicitado, actualiza la fila por ID y devuelve **Confirmada**. Borrar reservas o platos también requiere POST en la web.
5. Desde Postman consulta `GET /api/reservas` con Bearer. Localiza la misma fila por ID y comprueba sede y estado. Reinicia Spring con la misma base y repite la consulta. Ese paso demuestra que web y API comparten persistencia.

## 4. Tú demuestras la integración de platos

Entra como `admin`, abre **Agregar Nuevo Producto** y selecciona una categoría existente. [ProductoController](src/main/java/com/huarique/app/controller/ProductoController.java) valida el formulario y delega en el mismo `PlatoApiService` que usa la API. Consulta el plato en Postman y compara ID, precio y categoría. La ruta que antes buscaba una plantilla de precio ausente abre ahora el formulario de edición existente. El diseño sigue usando los componentes Bootstrap del proyecto.

Para explicar el cambio frente al avance 3: antes la web leía listas Java y la API leía MySQL. Ahora los controladores web de platos y reservas llaman a los servicios JPA. El menú informativo conserva su maquetación original; el panel administra los platos destacados.

## 5. Qué mostrar al cerrar

- El login, una reserva registrada y el panel donde se confirma.
- La misma reserva y el mismo plato consultados mediante JWT antes y después de reiniciar.
- El resultado real del Runner, incluyendo permisos y los casos anteriores de CRUD, validación y limpieza.
- En el código, abre primero el controlador, luego el servicio y por último el repositorio. Sigue el mismo ID durante la explicación.

## Dónde se probó y qué resultado dio

| Funcionalidad | Resultado esperado | Resultado observado | Estado |
|---|---|---|---|
| Login, salida y autorización | Abrir o rechazar las rutas según el rol | Maven verificó login válido e inválido, cierre de sesión y acceso de visitante, trabajador y administrador | Cumple |
| API protegida | 401 sin token, 200 con permiso y 403 sin el rol necesario | Newman obtuvo los tres códigos con las peticiones de Junior | Cumple |
| Integridad y vencimiento del JWT | Rechazar tokens alterados o vencidos | Ambos casos devolvieron 401 en las pruebas de Maven | Cumple |
| Formulario público de reserva | Rechazar teléfono inválido y aceptar datos válidos | Apareció la validación del teléfono; Juan Garcia pudo reservar para cuatro personas en Sede Castilla | Cumple |
| Gestión de reservas | Confirmar desde el panel y conservar la fila | El trabajador confirmó la reserva en Chrome; tras reiniciar Spring, la API devolvió el mismo ID, sede y estado | Cumple |
| Platos en MySQL | Consultar desde la API el plato registrado en la web | El plato volvió a aparecer con el mismo ID, precio y categoría tras reiniciar | Cumple |
| Regresión del avance 3 | Mantener los casos CRUD y de validación | El Runner completó 41 peticiones y 67 aserciones, incluidas las de JWT, con cero fallos | Cumple |

Las 28 pruebas de Maven se ejecutaron con H2. La verificación de navegador, el Runner y el reinicio se hicieron sobre una instancia aislada de MySQL 8 con el catálogo de demostración del repositorio.

**Evidencias:** [login](postman/evidencias-final/login.png), [confirmación del visitante](postman/evidencias-final/reserva.png), [panel de reservas](postman/evidencias-final/panel-reservas.png), [formulario de plato](postman/evidencias-final/plato.png) y [resultado de cada petición del Runner](postman/evidencias-final/runner.txt).
