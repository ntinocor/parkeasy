# ParkEasy

Microservicio que calcula el importe de los tickets de un aparcamiento. Spring Boot 3.3,
Java 17, arquitectura hexagonal, datos en memoria (sin base de datos ni Docker).

## Arquitectura

```
com.pe.parkeasy
|-- domain                    (sin Spring ni Jakarta)
|   |-- model                 Ticket, TicketDetalle, CalculadoraTarifa
|   |-- exception             TicketNoEncontradoException
|   `-- port
|       |-- in                ConsultarTicketUseCase
|       `-- out               TicketRepositoryPort
|-- application.service       TicketService
`-- infrastructure
    |-- adapter/in/rest       TicketController, GlobalExceptionHandler, dto/TicketResponse
    |-- adapter/out/persistence  InMemoryTicketRepository
    `-- config                BeanConfig, ParkingProperties
```

## Ejecutar

```
mvn -q package
mvn spring-boot:run
```

La aplicacion escucha en `http://localhost:8080`. Para detenerla: Ctrl+C en la terminal.

## Validador del taller

```
mvn -q test -Dtest=Validador
```

Muestra OK o XX por criterio y la linea `PUNTAJE: N / 20`. No arranca la aplicacion.

## Endpoints

| Metodo | URL | Respuesta |
|---|---|---|
| GET | /api/tickets/{id} | 200 `{id, duracionMinutos, abonado, importe}` · 404 ProblemDetail |
| GET | /actuator/health | 200 `{"status":"UP"}` |

## Postman

Importa `ParkEasy.postman_collection.json`:

- `GET http://localhost:8080/api/tickets/T-001` -> 200, importe 5.00
- `GET http://localhost:8080/api/tickets/T-002` -> 200, importe 15.00 (tope diario)
- `GET http://localhost:8080/api/tickets/T-003` -> 200, importe 2.00 (abonado)
- `GET http://localhost:8080/api/tickets/T-999` -> 404, title "Ticket no encontrado"

## Tickets de prueba

| id | minutos | abonado |
|---|---|---|
| T-001 | 90 | no |
| T-002 | 600 | no |
| T-003 | 60 | si |

## Trabajo con agentes

`.github/agents/` trae los agentes Discovery, PM-PO, Architect y Developer, y `.github/skills/`
sus procedimientos. La deuda conocida esta en `HALLAZGOS.md`; el contrato, en `docs/ENDPOINTS.md`.
