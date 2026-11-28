# Avance 4 · Plan de trabajo de código para El Huarique de Luis

Partimos del avance 3. El objetivo es que un visitante pueda reservar, un trabajador pueda atender esa reserva y un administrador pueda gestionar los platos. La web y la API deben trabajar con los mismos datos de MySQL y comprobar los permisos en el servidor.

## Qué existe antes de empezar

- **Web.** El proyecto ya tiene Bootstrap, Thymeleaf, un modal de login, formularios de platos y reservas y un panel de trabajador. `LoginController` verifica una clave fija y `HomeController` decide si muestra el panel mediante un atributo de sesión.
- **Persistencia.** La API ya utiliza Spring Data JPA, MySQL, relaciones plato–categoría y reserva–sede, validadores y servicios como `PlatoApiService` y `ReservaApiService`. Los controladores web todavía usan los servicios en memoria `PlatoService` y `ReservaService`.
- **Seguridad pendiente.** Faltan Spring Security, permisos por rol y JWT. Hay acciones que cambian datos mediante GET y la colección Postman del avance 3 todavía llama a la API sin token.

## 1. Percy — Formulario de login y cierre de sesión

**Tu parte es la interfaz de acceso.** Parte del modal que ya existe en `src/main/resources/templates/index.html` y del comportamiento de `static/main.js`. Corresponde a autenticación web de las semanas 13 y 14.

1. Conservar un solo formulario que envíe por POST a `/login`, con los campos `usuario` y `clave`. Mostrar un mensaje si las credenciales fallan y permitir reabrir el modal para intentarlo otra vez.
2. Cambiar los enlaces de salida por formularios POST a `/logout` con `th:action`. Dejar accesibles el ingreso y la salida tanto en escritorio como en móvil.
3. Mantener pública la carta y la reserva de mesa. Preparar los controles del panel para que se muestren según los indicadores `esTrabajador` y `esAdmin` que Franco enviará desde el controlador.

**Entrega a Franco:** formulario, nombres de campos, rutas y estados visuales acordados. Percy puede comprobar la vista antes de entregar. El login válido, el error y el cierre de sesión se comprueban con la seguridad del paso 2.

## 2. Franco — Autenticación web y permisos

**Tu parte es que el servidor decida quién entra y qué puede hacer.** Trabaja en `pom.xml`, una configuración web en `config/`, `LoginController` y `HomeController`. Corresponde a Spring Security y autorización de las semanas 13 y 14.

1. Agregar Spring Security. Configurar dos cuentas de demostración, `trabajador` y `admin`, con roles `TRABAJADOR` y `ADMIN`. Tomar sus claves de variables de entorno y usar BCrypt. Reemplazar la comparación de credenciales y el indicador manual de sesión por la autenticación de Spring.
2. Conectar `formLogin` al formulario de Percy. Mantener CSRF en la web y habilitar la salida por POST. Proteger las rutas de acuerdo con la tabla inferior, incluso cuando se abran escribiendo la URL directamente.
3. En `HomeController`, tomar los roles del usuario autenticado y entregar a Thymeleaf los indicadores acordados. Cargar reservas y clientes frecuentes solamente para el personal autorizado. Dejar las rutas de la API protegidas hasta integrar la cadena JWT en el paso 4.

**Entrega a Junior:** cuentas y roles funcionales, nombres de rutas y matriz de permisos. **Comprobación:** al abrir `/productos/nuevo`, el visitante debe ir al login, el trabajador debe recibir 403 y el administrador debe ver el formulario.

| Acción propuesta | Visitante | Trabajador | Administrador |
|---|---|---|---|
| Ver carta y registrar reserva en la web | Sí | Sí | Sí |
| Ver reservas y clientes frecuentes, atender o cancelar una reserva | — | Sí | Sí |
| Crear, editar y eliminar platos | — | — | Sí |
| Consultar la API y gestionar reservas mediante JWT | — | Sí | Sí |
| Modificar platos y categorías mediante JWT | — | — | Sí |

## 3. Junior — Preparar las pruebas de la API en Postman

**Tu parte es adaptar la colección que ya funciona para el avance 3.** Trabaja en `postman/Huarique-API.postman_collection.json`. Las peticiones y sus pruebas verifican la autenticación y autorización con JWT de la semana 15.

1. Acordar con el cuarto integrante el contrato de `POST /api/auth/token`: enviar `usuario` y `clave` en JSON y leer `access_token` en la respuesta. Agregar esta petición al comienzo de la colección.
2. Preparar variables locales para la URL, credenciales de demostración y tokens. Configurar la colección para enviar `Authorization: Bearer <token>`. Conservar los casos CRUD y sus comprobaciones de validación del avance 3. Mantener claves y tokens activos fuera del archivo que se comparte.
3. Añadir tres casos con resultado esperado: consultar reservas sin token debe dar **401**, consultar con token de trabajador debe dar **200** e intentar crear una categoría con ese mismo token debe dar **403**. Dejar el resto del CRUD de administración con token de administrador.

**Entrega al cuarto integrante:** colección lista para ejecutar, variables requeridas y resultados esperados. El endpoint de emisión se programa en el paso 4. Hasta entonces, los casos quedan preparados y pendientes de ejecución.

## 4. Yo — JWT, integración con MySQL y verificación final

**Mi parte es la de mayor complejidad y va al final.** Recibo el login de Percy, la configuración y roles de Franco y la colección de Junior. Completo el recorrido de punta a punta y reviso todo el código integrado.

1. **Implementar JWT según la semana 15.** Incorporar los módulos `jjwt-api`, `jjwt-impl` y `jjwt-jackson`. Implementar el endpoint acordado con Junior usando el mismo autenticador de la web. Firmar los tokens con una clave externa y configurar su duración. Verificar firma y vencimiento en cada petición protegida.
2. **Integrar las dos formas de acceso.** Configurar una cadena específica para `/api/**` que use Bearer y funcione sin sesión. Aplicar allí los permisos de la tabla. Verificar que la web conserve su sesión y CSRF, y que una cookie de login web por sí sola no permita consultar la API.
3. **Unificar los datos de los formularios y la API.** Adaptar `HomeController`, `ProductoController` y `ReservaController` para reutilizar los servicios JPA del avance 3. Cargar categorías y sedes reales en los formularios, conservar el estado de cada reserva en MySQL y aplicar los validadores también al recibir datos de la web. Resolver la ruta de edición de precio que actualmente apunta a una plantilla ausente.
4. **Cerrar las operaciones que cambian datos.** Pasar a POST la eliminación de platos y reservas y el cambio de estado de reserva en la web. Ajustar botones, formularios y solicitudes JavaScript para que envíen CSRF. Verificar en el servidor el rol, el identificador y el estado solicitado.
5. **Ejecutar y registrar las pruebas.** Trabajar contra una base de demostración. Ejecutar Maven, el flujo en navegador y la colección de Junior. Si falla un caso, corregir el módulo y repetir la prueba. Completar la matriz inferior con el resultado observado y tomar las capturas del login, los módulos y las respuestas JWT que pide la estructura del proyecto.

| Prueba de cierre | Resultado esperado |
|---|---|
| Login válido, inválido y cierre de sesión | Acceso con la clave correcta, mensaje con la incorrecta y pérdida de acceso privado al salir |
| Abrir la misma ruta de productos con dos roles | El trabajador recibe 403 y el administrador puede gestionar platos |
| Crear un plato desde la web y buscarlo por la API | Coinciden el ID, nombre, precio y categoría, incluso tras reiniciar con la misma BD |
| Reservar como visitante y confirmar como trabajador | La web y la API muestran la misma reserva y el estado persiste tras reiniciar |
| Enviar teléfono inválido u hora fuera de atención | El servidor muestra un error y no inserta la reserva |
| Usar JWT válido, ausente, alterado y vencido | El válido permite la operación autorizada y los otros tres reciben 401 |
| Usar JWT válido con rol insuficiente | Respuesta 403 y datos intactos |
| Enviar un cambio web sin CSRF o intentar eliminar mediante GET | La operación no se ejecuta |
| Ejecutar el Runner del avance 3 con la autenticación nueva | El CRUD, las validaciones y los códigos esperados siguen funcionando |

Para el informe final, anotar por caso el resultado obtenido y su estado después de ejecutarlo. Las evidencias salen de los mismos módulos que implementa cada integrante. Las sesiones 31 y 32 de la semana 16 no detallan requisitos técnicos adicionales en los PDF entregados.
