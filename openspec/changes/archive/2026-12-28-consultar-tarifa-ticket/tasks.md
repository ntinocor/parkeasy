# Tasks: consultar-tarifa-ticket

## 1. Pruebas de caracterizacion del comportamiento actual

- [x] Añadir una prueba de `CalculadoraTarifa` que confirme el comportamiento actual cero para 90 minutos sin abono.
- [x] Añadir una prueba de `CalculadoraTarifa` que confirme el comportamiento actual cero para 60 minutos con abono.
- [x] Añadir una prueba de `CalculadoraTarifa` que confirme el comportamiento actual cero para 600 minutos sin abono.
- [x] Añadir una prueba de `CalculadoraTarifa` que confirme el comportamiento actual cero para 600 minutos con abono.
- [x] Añadir o completar pruebas de `TicketService` que caractericen la consulta de T-001 y la excepcion de T-999.
- [x] Añadir o completar pruebas HTTP que caractericen la ausencia del endpoint y del manejo 404 antes del cambio.
- [x] Ejecutar `mvn test` y verificar que las pruebas de caracterizacion pasan antes de modificar el comportamiento.
- [x] Registrar las fallas de las pruebas de aceptacion como resultado esperado antes de la correccion, sin desactivar ni ignorar ninguna prueba.

## 2. Pruebas de aceptacion de las nuevas funcionalidades

- [x] Añadir una prueba de aceptacion para 90 minutos sin abono: una hora iniciada completa mas otra hora iniciada completa, importe esperado `5.00`.
- [x] Añadir una prueba de aceptacion para 60 minutos con abono: una hora iniciada completa, descuento del 20 % aplicado antes del tope, importe esperado `2.00`.
- [x] Añadir una prueba de aceptacion para 600 minutos sin abono: 10 horas iniciadas completas sin descuento y tope diario, importe esperado `15.00`.
- [x] Añadir una prueba de aceptacion para 600 minutos con abono: 10 horas iniciadas completas, descuento del 20 % y posterior aplicacion del tope diario, importe esperado `15.00`.
- [x] Añadir una prueba de aceptacion para cero minutos: importe esperado `0.00`.
- [x] Verificar en las pruebas de aceptacion que el importe usa dos decimales y redondeo `HALF_UP`.
- [x] Añadir una prueba de aceptacion de configuracion para `parking.precio-hora: 2.50`, `parking.descuento-abonado: 0.20` y `parking.maximo-diario: 15.00`.
- [x] Añadir pruebas HTTP de aceptacion para 200 en T-001, T-002 y T-003.
- [x] Añadir una prueba HTTP de aceptacion para 404 con `application/problem+json` en T-999.

## 3. H-PKE-01 - Configuracion valida

- [x] Añadir `@ConfigurationProperties(prefix = "parking")` a `ParkingProperties`.
- [x] Declarar `parking.precio-hora: 2.50`, `parking.descuento-abonado: 0.20` y `parking.maximo-diario: 15.00` en `application.yml`.
- [x] Revisar `BeanConfig` para entregar a `CalculadoraTarifa` las propiedades enlazadas sin usar tarifas nulas como fallback.
- [x] Ejecutar las pruebas focalizadas de configuracion y arrancar la aplicacion para comprobar las propiedades.

## 4. H-PKE-04 - Calculo correcto

- [x] Implementar horas iniciadas en `CalculadoraTarifa`.
- [x] Cobrar cada fraccion iniciada como una hora completa.
- [x] Implementar descuento de abonado antes del tope diario.
- [x] Aplicar el tope diario y redondear con `HALF_UP` a escala dos.
- [x] Ejecutar las pruebas unitarias de calculadora y las pruebas de `TicketService`.
- [x] Ejecutar las pruebas de aceptacion para 600 minutos sin abono y con abono.

## 5. H-PKE-02 - Exposicion HTTP

- [x] Anotar `TicketController` con `@RestController` y `@RequestMapping("/api/tickets")`.
- [x] Añadir el metodo GET con `@GetMapping("/{id}")` y `@PathVariable("id")`.
- [x] Convertir `TicketDetalle` a `TicketResponse` sin cambiar el cuerpo protegido.
- [x] Ejecutar las pruebas HTTP 200 de T-001, T-002 y T-003.

## 6. H-PKE-03 - Error 404

- [x] Implementar `@RestControllerAdvice` en `GlobalExceptionHandler`.
- [x] Añadir `@ExceptionHandler(TicketNoEncontradoException.class)` que devuelva `ProblemDetail` 404.
- [x] Fijar `title`, `status`, `detail` e `instance` conforme al contrato.
- [x] Ejecutar la prueba HTTP de T-999 y verificar `application/problem+json`.

## 7. Verificacion final

- [x] Actualizar las pruebas de caracterizacion que documentaron el importe cero para 90, 60 y 600 minutos una vez corregidos los defectos, reemplazando la expectativa cero por los importes funcionales aprobados.
- [x] Mantener las pruebas de caracterizacion que protegen los contratos existentes: consulta de T-001, identificador y duracion, excepcion de T-999 y estructura del detalle.
- [x] Mantener las pruebas del endpoint HTTP existente y del contenido de 200/404 definido en `docs/ENDPOINTS.md`; actualizar solo las expectativas que eran defectos conocidos.
- [x] Ejecutar `mvn test`.
- [x] Verificar que `domain/` no importa Spring ni Jakarta.
- [x] Verificar que `docs/ENDPOINTS.md` no cambia.
- [x] Revisar que no se introducen tickets abiertos ni cambios fuera del issue confirmado.
