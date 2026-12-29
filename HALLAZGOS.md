# Hallazgos de ParkEasy

Matriz de deuda del endpoint de consulta de tickets. Cada hallazgo debe re-verificarse contra el
codigo actual antes de convertirse en issue.

| id | hallazgo | tipo | evidencia | severidad | estado |
|---|---|---|---|---|---|
| H-PKE-01 | Las tarifas no estan configuradas: ParkingProperties no esta enlazado y application.yml no tiene el bloque parking | Defecto | `infrastructure/config/ParkingProperties.java`, `application.yml` | alta | Pendiente |
| H-PKE-02 | No existe el endpoint GET /api/tickets/{id}: TicketController no tiene mapeos | Defecto | `infrastructure/adapter/in/rest/TicketController.java` | alta | Pendiente |
| H-PKE-03 | Un ticket inexistente no responde 404 con ProblemDetail: GlobalExceptionHandler esta vacio | Defecto | `infrastructure/adapter/in/rest/GlobalExceptionHandler.java` | alta | Pendiente |
| H-PKE-04 | CalculadoraTarifa devuelve siempre 0.00 | Defecto | `domain/model/CalculadoraTarifa.java` | alta | Pendiente |
| H-PKE-05 | No se pueden consultar tickets abiertos (sin hora de salida) | Riesgo | `domain/model/Ticket.java` (salida obligatoria) | media | Pendiente |
| H-PKE-06 | El log de consulta muestra el importe de cada ticket en INFO | Seguridad | `application/service/TicketService.java` | baja | Pendiente |
