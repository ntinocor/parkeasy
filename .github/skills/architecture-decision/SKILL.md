---
name: architecture-decision
description: Evalua el impacto tecnico de un cambio aprobado en ParkEasy y lo divide en pasos incrementales. Usar al escribir design.md o tasks.md.
---
# Architecture Decision

## Procedimiento
1. Lee proposal y specs aprobados.
2. Mapea componentes afectados por capa (domain, application, infrastructure).
3. Lista contratos protegidos y si el cambio los altera.
4. Compara al menos dos alternativas y explica la elegida.
5. Define estrategia incremental: caracterizacion -> cambio minimo -> pruebas nuevas.
6. Riesgos, trade-offs y rollback.

## Reglas brownfield
- una reescritura no es la opcion por defecto;
- compatibilidad observable primero, salvo decision explicita;
- separar deuda descubierta de deuda comprometida.
