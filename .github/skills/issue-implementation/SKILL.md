---
name: issue-implementation
description: Implementa un cambio aprobado de ParkEasy de forma incremental y protegida por pruebas. Usar al ejecutar tasks.md.
---
# Issue Implementation

## Precondiciones
No empezar sin proposal, specs, design y tasks aprobados.

## Procedimiento
1. Lee el cambio completo.
2. Ejecuta las tareas de caracterizacion y registra el baseline (`mvn test`).
3. Implementa el cambio minimo de la siguiente tarea.
4. Ejecuta `mvn test` tras cada cambio significativo.
5. Marca la tarea `- [x]` solo con evidencia.
6. Registra riesgos residuales y deuda nueva como CANDIDATO.

## Reglas
- no reescribir; no cambiar contratos fuera del scope; no desactivar pruebas; no inventar resultados.
