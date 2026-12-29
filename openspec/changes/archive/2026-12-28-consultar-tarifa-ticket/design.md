# Design: consultar-tarifa-ticket

## Contexto

La propuesta aprobada conjunta H-PKE-01, H-PKE-02, H-PKE-03 y H-PKE-04 porque hacen falta para que `GET /api/tickets/{id}` funcione de extremo a extremo.

El proyecto mantiene una arquitectura hexagonal con clases publicas y paquetes existentes. Ya existen puertos, servicio, repositorio en memoria, modelo `TicketDetalle`, calculadora y adaptadores, pero:

- las tarifas no estan enlazadas a `application.yml`;
- el controlador no esta expuesto como REST;
- el manejador de excepciones no traduce el error;
- `CalculadoraTarifa.calcular` devuelve siempre cero.

## Goals

- Dar a la calculadora tarifas validas, observables y configuradas.
- Exponer `GET /api/tickets/{id}` con la respuesta 200 documentada.
- Traducir `TicketNoEncontradoException` a 404 `application/problem+json`.
- Calcular el importe con horas iniciadas, descuento, tope diario y HALF_UP.
- Preservar los contratos y nombres publicos existentes.

## Non-goals

- Modificar `docs/ENDPOINTS.md`.
- Cambiar la ruta, los metodos, los codigos o los cuerpos del contrato HTTP existente.
- Introducir tickets abiertos; H-PKE-05 no forma parte de este cambio.
- Redisenar repositorio, puertos, paquetes o arquitectura.
- Cambiar `/actuator/health`.

## Contratos protegidos

- `GET /api/tickets/{id}` permanece en `/api/tickets`.
- `200` de T-001 incluye `id`, `duracionMinutos`, `abonado` e `importe`.
- T-001 responde `5.00`, T-002 `15.00` y T-003 `2.00`.
- Ticket inexistente responde `404` con `title: Ticket no encontrado`, `status: 404`, `detail: No existe el ticket T-999` e `instance: /api/tickets/T-999`.
- `TicketController`, `GlobalExceptionHandler`, `ParkingProperties`, `CalculadoraTarifa`, `TicketService` y sus paquetes publicos conservan sus nombres.
- `domain/` no puede importar Spring ni Jakarta.
- El contrato existente de `/actuator/health` no cambia.

## Componentes afectados

### Domain

- `CalculadoraTarifa`: implementar el calculo mediante las horas iniciadas, el descuento de abonado aplicado antes del tope diario y el redondeo HALF_UP a dos decimales.
- No se modifica el contrato publico de `calcular(long, boolean)`.

### Application

- `TicketService` ya obtiene el ticket y delega el importe a `CalculadoraTarifa`; se conserva su flujo y excepcion de inexistencia.
- La caracterizacion debe verificar el detalle consultado y la propagacion de `TicketNoEncontradoException`.

### Infrastructure

- `ParkingProperties`: enlazar `parking.precio-hora`, `parking.descuento-abonado` y `parking.maximo-diario` mediante `@ConfigurationProperties(prefix = "parking")`.
- `application.yml`: declarar los valores `2.50`, `0.20` y `15.00`.
- `BeanConfig`: consumir las propiedades enlazadas sin fallback de tarifas nulas.
- `TicketController`: configurar `@RestController`, `@RequestMapping`, `@GetMapping`, `@PathVariable` y convertir `TicketDetalle` a `TicketResponse`.
- `GlobalExceptionHandler`: manejar `TicketNoEncontradoException` con `@RestControllerAdvice` y devolver `ProblemDetail` 404.
- `InMemoryTicketRepository`: conserva T-001, T-002 y T-003 sin cambios.

## Decisiones

### D1. Configuracion Spring dedicada

Se usara `ParkingProperties` con `@ConfigurationProperties` y el bloque `parking` de `application.yml`.

Alternativas consideradas:

1. Valores constantes dentro de `CalculadoraTarifa`: elimina la configuracion fallida, pero obliga a recompilar para cambiar tarifas y no cumple la configuracion observable requerida.
2. Una configuracion inline dentro de `BeanConfig`: evita un objeto enlazado, pero no expresa un contrato tipado ni cumple la forma esperada por el Validador.
3. `@ConfigurationProperties`: opcion elegida. Mantiene tipos `BigDecimal`, un prefijo claro y configuracion externa, y se integra con la arquitectura existente.

### D2. Implementacion minima de la calculadora

Se completa la clase existente con reglas deterministas:

1. cero minutos produce `0.00`;
2. cada hora iniciada se cobra como una hora completa: los minutos parciales se redondean hacia arriba a una hora completa; por ejemplo, 90 minutos cobran 2 horas completas;
3. las horas iniciadas usan `(minutos + 59) / 60`;
4. se multiplica el numero de horas completas por `precioHora`;
5. si es abonado, se aplica el descuento del `20 %` antes del tope;
6. se limita al tope diario;
7. se redondea a dos decimales con `HALF_UP`.

Los casos de 600 minutos deben proteger ambas variantes:

- sin abono, 10 horas iniciadas x 2.50 producen 25.00, que el tope diario limita a 15.00;
- con abono, 10 horas iniciadas x 2.50 producen 25.00, el descuento del 20 % produce 20.00 y el tope diario limita el importe a 15.00.

Alternativas consideradas:

1. Calcular en `TicketService`: distribuye una regla de dominio en la capa application y cambia su responsabilidad.
2. Crear una nueva clase de tarifas: seria reutilizable pero innecesaria para el alcance brownfield.
3. Completar `CalculadoraTarifa`: opcion elegida porque conserva la responsabilidad de dominio ya definida.

### D3. 404 mediante el manejador global

El controlador propaga `TicketNoEncontradoException` y `GlobalExceptionHandler` genera el `ProblemDetail`.

Alternativas consideradas:

1. Capturar la excepcion en `TicketController`: acopla el adaptador al formato de error y duplica la politica.
2. Devolver `ResponseEntity` desde el caso de uso: mezcla transporte HTTP con application/domain.
3. `@RestControllerAdvice`: opcion elegida. Centraliza la traduccion HTTP y conserva el dominio libre de Spring.

## Estrategia incremental

1. Añadir pruebas de caracterizacion antes del cambio: unidades de calculadora, detalles del servicio, configuracion y contrato HTTP.
2. Las pruebas de caracterizacion deben pasar antes de modificar el comportamiento. Deben fijar el comportamiento actual observado, incluidos los defectos documentados, sin usarse como una prueba aprobatoria del comportamiento objetivo.
3. Ejecutar `mvn test` y registrar el resultado verde de las caracterizaciones y las fallas esperadas de las pruebas de aceptacion; no desactivar ni ignorar pruebas.
4. Activar primero la configuracion H-PKE-01.
5. Completar la calculadora H-PKE-04 y ejecutar las pruebas de tarifa.
6. Exponer el controlador y probar las respuestas 200 H-PKE-02.
7. Añadir el `ProblemDetail` 404 H-PKE-03 y probar T-999.
8. Actualizar las pruebas de caracterizacion que documentaron los defectos para reflejar el comportamiento corregido, conservando las pruebas que protegen los contratos existentes.
9. Ejecutar `mvn test` completo y revisar el Validador.

## Riesgos y trade-offs

- Valores nulos o negativos en tarifas pueden producir un importe invalido. La implementacion debe evitar fallback a valores cero y puede fallar al arrancar si la configuracion no es valida.
- El descuento debe representarse como fraccion (`0.20`) y no como porcentaje entero.
- El tope se aplica despues del descuento, no antes.
- `minutos` negativos o tarifas nulas son casos no definidos por la propuesta; no se debe ampliar el contrato sin una decision aprobada.
- Pruebas HTTP demasiado acopladas a serializacion pueden ocultar diferencias de escala o formato; se verificara el JSON y el tipo `application/problem+json`.

## Rollback

- Revertir los cambios funcionales por capas, dejando intactos tests y documentacion.
- Restaurar `application.yml` sin el bloque `parking` solo revertiria el parche; no es una configuracion segura para el sistema objetivo.
- Si falla una fase, deshacer esa fase y conservar las pruebas de caracterizacion correspondientes para continuar desde el punto verificable anterior.
