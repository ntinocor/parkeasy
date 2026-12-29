# Pruebas de ParkEasy

- `mvn test`: pruebas del proyecto. Hoy solo existe `TicketServiceTest` (consulta y ticket inexistente).
- No hay pruebas de `CalculadoraTarifa` ni del controlador REST.
- `mvn -q test -Dtest=Validador`: Validador del taller (no es una prueba funcional; nunca falla el build).

Tickets de prueba (en memoria, se reinician al arrancar):

| id | entrada | salida | minutos | abonado |
|---|---|---|---|---|
| T-001 | 2026-12-10 08:00 | 09:30 | 90 | no |
| T-002 | 2026-12-10 08:00 | 18:00 | 600 | no |
| T-003 | 2026-12-10 10:00 | 11:00 | 60 | si |
