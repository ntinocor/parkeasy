---
name: discovery-analysis
description: Procedimiento para investigar ParkEasy y producir hallazgos con evidencia sin modificarlo. Usar cuando haya que entender el sistema o priorizar deuda antes de cambiar codigo.
---
# Discovery Analysis

## Procedimiento
1. Identifica el alcance exacto (componente, endpoint).
2. Lee README, estructura, `docs/ENDPOINTS.md`, `docs/TESTING.md` y las pruebas.
3. Re-verifica cada hallazgo de `HALLAZGOS.md` contra el codigo actual.
4. Formula hipotesis; no las declares hallazgo sin evidencia.
5. Por cada hallazgo registra en `ISSUES.md`:

```markdown
### H-XXX-NN <titulo>
- Estado: CANDIDATO
- Evidencia: archivo y simbolo
- Impacto:
- Prioridad propuesta:
- Contrato potencialmente afectado:
- Como validarlo:
```

6. Como maximo 5 hallazgos. Detente para revision humana.

## Reglas
- no modificar codigo; no inventar vulnerabilidades; no confundir preferencia estetica con defecto.
