# consultar-tarifa-ticket Specification

## Purpose

Permitir que la consulta HTTP de un ticket devuelva su duración, condición de abonado y importe calculado conforme a las tarifas vigentes, con errores HTTP observables para tickets inexistentes.

## Requirements

### Requirement: H-PKE-01 - Configuración válida de tarifas
El sistema SHALL disponer de una configuración válida de tarifas para consultar el importe de un ticket sin producir importes inválidos.

#### Scenario: Consulta con tarifas configuradas
- **WHEN** se realiza la consulta de un ticket con el precio por hora configurado a `2.50`, el descuento de abonado a `20 %` y el tope diario a `15.00`
- **THEN** el importe de la respuesta SHALL calcularse con esas reglas de tarifa
- **AND** el importe SHALL ser válido y no SHALL depender del valor cero usado para una tarifa ausente

#### Scenario: Cero minutos no genera cobro
- **WHEN** se consulta un ticket cerrado cuya duración es `0` minutos
- **THEN** el campo `importe` SHALL ser `0.00`

### Requirement: H-PKE-02 - Exposición de la consulta HTTP
El sistema SHALL exponer `GET /api/tickets/{id}` y devolver la representación HTTP del ticket solicitado.

#### Scenario: Consulta exitosa de T-001
- **WHEN** se solicita `GET /api/tickets/T-001`
- **THEN** responde `200`
- **AND** el cuerpo incluye `"id": "T-001"`, `"duracionMinutos": 90`, `"abonado": false` y `"importe": 5.00`

#### Scenario: Consulta exitosa de T-002
- **WHEN** se solicita `GET /api/tickets/T-002`
- **THEN** responde `200`
- **AND** el cuerpo incluye `"id": "T-002"` y `"importe": 15.00`

#### Scenario: Consulta exitosa de T-003
- **WHEN** se solicita `GET /api/tickets/T-003`
- **THEN** responde `200`
- **AND** el cuerpo incluye `"id": "T-003"` y `"importe": 2.00`

### Requirement: H-PKE-03 - Error 404 con ProblemDetail
El sistema SHALL traducir la inexistencia de un ticket a una respuesta HTTP 404 con el formato `application/problem+json` documentado.

#### Scenario: Ticket inexistente
- **WHEN** se solicita `GET /api/tickets/T-999`
- **THEN** responde `404`
- **AND** el tipo de contenido SHALL ser `application/problem+json`
- **AND** el contenido tiene `title` con `Ticket no encontrado`
- **AND** el contenido tiene `status` igual a `404`
- **AND** `detail` es `No existe el ticket T-999`
- **AND** `instance` es `/api/tickets/T-999`

### Requirement: H-PKE-04 - Cálculo correcto del importe
El sistema SHALL calcular el importe consultable del ticket mediante las reglas de tarifas observables y devolverlo redondeado a dos decimales con HALF_UP.

#### Scenario: Ticket de 90 minutos
- **WHEN** se consulta un ticket cerrado de `90` minutos que no es abonado
- **THEN** el sistema SHALL cobrar `2` horas iniciadas a `2.50` por hora
- **AND** el campo `importe` SHALL ser `5.00`

#### Scenario: Ticket abonado de 60 minutos
- **WHEN** se consulta un ticket cerrado de `60` minutos que es abonado
- **THEN** el sistema SHALL cobrar `1` hora iniciada a `2.50`
- **AND** SHALL aplicar el descuento del `20 %` antes del tope diario
- **AND** el campo `importe` SHALL ser `2.00`

#### Scenario: Ticket abonado de 600 minutos y tope diario
- **WHEN** se consulta un ticket cerrado de `600` minutos que es abonado
- **THEN** el sistema SHALL cobrar `10` horas iniciadas a `2.50`, obteniendo `25.00`
- **AND** SHALL aplicar el descuento del `20 %`, obteniendo `20.00`
- **AND** SHALL aplicar después el tope diario de `15.00`
- **AND** el campo `importe` SHALL ser `15.00`

#### Scenario: Fracción de 90 minutos sin abonado
- **WHEN** se calcula el importe de un ticket cerrado de `90` minutos sin descuento
- **THEN** el redondeo SHALL aplicarse a dos decimales con la regla HALF_UP
- **AND** el campo `importe` SHALL ser `5.00`
