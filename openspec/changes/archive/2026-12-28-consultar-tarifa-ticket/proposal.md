# Proposal

## Why

El servicio debe consultar un ticket y devolver su tarifa calculada mediante `GET /api/tickets/{id}`, pero H-PKE-02 impide exponer el endpoint, H-PKE-03 impide tratar de forma compatible el ticket inexistente y H-PKE-04 hace que el importe sea siempre cero. H-PKE-01 impide además disponer de una configuración válida de tarifas. Los cuatro issues van juntos porque ninguno permite, por sí solo, que la consulta HTTP sea correcta de extremo a extremo: falta la configuración de entrada, la exposición HTTP, la traducción de errores y el cálculo real. H-PKE-01, H-PKE-02, H-PKE-03 y H-PKE-04 son, por tanto, requisitos indivisibles de una misma capacidad observable.

## What Changes

- H-PKE-01: las tarifas deberán provenir de una configuración válida sin dejar importes inválidos como resultado.
- H-PKE-02: deberá quedar disponible la consulta HTTP de tickets según el contrato existente.
- H-PKE-03: una consulta de un ticket inexistente deberá recibir una respuesta 404 con formato `application/problem+json` conforme al contrato existente.
- H-PKE-04: el importe del ticket deberá calcularse con las tarifas y reglas configuradas, y la respuesta deberá reflejar el importe correcto.

## Capabilities

### New Capabilities

- `consultar-tarifa-ticket`: consulta HTTP de un ticket y devolución observable de su importe calculado, incluyendo respuestas 200 y 404.

### Modified Capabilities

- Ninguna.

## Impact

- API HTTP: `GET /api/tickets/{id}` y `GET /api/tickets/T-999`.
- Contrato HTTP existente: `docs/ENDPOINTS.md`.
- Configuración de tarifas y cálculo de importes asociado a los tickets consultados.
- Declaración sobre documentación: este cambio no modifica `docs/ENDPOINTS.md`. Resuelve los marcadores pendientes H-PKE-02 y H-PKE-03 para hacer efectivo el contrato ya documentado, sin cambiar sus rutas, códigos HTTP ni cuerpos.
