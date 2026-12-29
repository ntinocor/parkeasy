---
name: spec-writing
description: Convierte un issue CONFIRMADO de ParkEasy en specs OpenSpec verificables. Usar cuando haya que escribir proposal o specs de un cambio.
---
# Spec Writing

## Procedimiento
1. Identifica el issue fuente y su evidencia.
2. Describe el comportamiento actual relevante.
3. Registra que comportamiento se preserva (contrato de `docs/ENDPOINTS.md`).
4. Separa alcance y fuera de alcance.
5. Escribe requisitos con SHALL y escenarios:

```markdown
### Requirement: <nombre>
El sistema SHALL ...

#### Scenario: <caso>
- **WHEN** POST /api/... con ...
- **THEN** responde ... con ...
```

6. Registra supuestos y preguntas abiertas.
7. No prescribas implementacion. Detente para revision humana.
