# Candidatos de ParkEasy

### H-PKE-01 Tarifas no configuradas
- Estado: CONFIRMADO
- Evidencia: `ParkingProperties.java` no tiene `@ConfigurationProperties`; `application.yml` no define el bloque `parking`; `BeanConfig.calculadoraTarifa` usa un fallback con valores nulos.
- Impacto: La aplicación puede arrancar sin tarifas y entregar importes inválidos o un valor cero.
- Prioridad propuesta: Alta
- Contrato potencialmente afectado: Importes de `GET /api/tickets/{id}`.
- Como validarlo: Ejecutar con el bloque `parking` configurado y comprobar precio por hora, descuento de abonado y máximo diario.

### H-PKE-02 Falta el endpoint HTTP de consulta
- Estado: CONFIRMADO
- Evidencia: `TicketController` no tiene `@RestController`, `@RequestMapping`, `@GetMapping` ni `@PathVariable`.
- Impacto: `GET /api/tickets/{id}` no queda expuesto aunque el caso de uso sí pueda consultar tickets.
- Prioridad propuesta: Alta
- Contrato potencialmente afectado: `GET /api/tickets/{id}` respuesta 200.
- Como validarlo: Levantar la aplicación y consultar `T-001`, `T-002` y `T-003`; verificar ruta, método y cuerpo JSON.

### H-PKE-03 No existe traducción 404 con ProblemDetail
- Estado: CONFIRMADO
- Evidencia: `GlobalExceptionHandler` está vacío y no maneja `TicketNoEncontradoException`; `TicketNoEncontradoException` sí contiene el mensaje con el id.
- Impacto: Un ticket inexistente no recibe el formato `application/problem+json` ni el título y estado definidos.
- Prioridad propuesta: Alta
- Contrato potencialmente afectado: `GET /api/tickets/T-999`, respuesta 404.
- Como validarlo: Consultar `T-999` y comprobar 404, `title`, `detail`, `status` e `instance`.

### H-PKE-04 La calculadora siempre devuelve cero
- Estado: CONFIRMADO
- Evidencia: `CalculadoraTarifa.calcular` devuelve `BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)`; no usa ninguno de sus tres parámetros de tarifa. La suite confirma en su salida que `T-001` produce `0.00`.
- Impacto: Todos los importes calculados son incorrectos, incluso si el ticket y el servicio funcionan.
- Prioridad propuesta: Alta
- Contrato potencialmente afectado: Campo `importe` y valores de prueba 5.00, 15.00 y 2.00.
- Como validarlo: Probar horas empezadas, abonados, topes diarios y redondeo HALF_UP con casos como 90, 600 y 60 minutos.

### H-PKE-05 No se pueden representar tickets abiertos
- Estado: CANDIDATO
- Evidencia: `Ticket` exige `entrada != null`, `salida != null` y que `salida` no sea anterior a `entrada`; además su constructor rechaza esa representación.
- Impacto: No se pueden crear ni consultar tickets mientras todavía están abiertos sin hora de salida; `duracionMinutos()` no contempla ese estado.
- Prioridad propuesta: Media
- Contrato potencialmente afectado: Potencial ampliación de consulta de tickets abiertos; no está definido en `docs/ENDPOINTS.md`.
- Como validarlo: Confirmar primero si el requisito incluye tickets abiertos y, si procede, verificar que el dominio puede recibir salida nula y calcular duración sin exponer un importe cerrado.
