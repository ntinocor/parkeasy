# Contrato HTTP de ParkEasy

Base: `http://localhost:8080`

## GET /api/tickets/{id}  (pendiente: H-PKE-02)

Respuesta 200:

```json
{ "id": "T-001", "duracionMinutos": 90, "abonado": false, "importe": 5.00 }
```

Ticket inexistente, 404 (`application/problem+json`, pendiente: H-PKE-03):

```json
{ "type": "about:blank", "title": "Ticket no encontrado", "status": 404,
  "detail": "No existe el ticket T-999", "instance": "/api/tickets/T-999" }
```

## GET /actuator/health

200 `{"status":"UP"}`. No cambia.
