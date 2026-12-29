# ParkEasy · Prompts de GitHub Copilot

Formación AI Engineering · Sesiones 5 y 6 · Desarrollo guiado por especificaciones con OpenSpec

Los bloques siguen el orden de ejecución. Las intervenciones marcadas como resumen reconstruyen el pedido cuando la captura muestra solo una parte del mensaje.

## Discovery · Análisis del proyecto

~~~text
Analiza parkeasy-base sin modificar código.
Parte de HALLAZGOS.md, re-verifica cada hallazgo y registra los candidatos en ISSUES.md.
~~~

**Gate 1 · Confirmación del alcance (resumen)**

~~~text
Confirmo H-PKE-01, H-PKE-02, H-PKE-03 y H-PKE-04.
El resto queda CANDIDATO.
~~~

## PM-PO · Propuesta y especificaciones (resumen)

~~~text
Usa ISSUES.md (solo CONFIRMADOS) y docs/ENDPOINTS.md como baseline.
Crea el cambio OpenSpec consultar-tarifa-ticket con proposal.md y specs.
En el proposal cita H-PKE-01, H-PKE-02, H-PKE-03 y H-PKE-04 y por qué van juntos.
Define un requisito por issue.
~~~

~~~text
Ajusta las specs para que los escenarios sean verificables con las reglas de negocio
de ParkEasy. Incluye importes esperados y la respuesta 404 para tickets inexistentes.
No generes todavía design.md ni tasks.md.
~~~

## Architect · Diseño y planificación

~~~text
Lee proposal.md y specs/ aprobados de consultar-tarifa-ticket.
Crea design.md y tasks.md con la caracterización primero.
No implementes.
~~~

**Gate 2 · Revisión del plan (resumen)**

~~~text
Antes de aprobar el diseño y las tareas, realiza los siguientes ajustes:
- Aclara en design.md que cada hora iniciada se cobra como una hora completa.
- Separa las pruebas de caracterización del comportamiento actual de las pruebas
  de las nuevas reglas en tasks.md.
~~~

## Developer · Caracterización (resumen)

~~~text
Lee el cambio consultar-tarifa-ticket completo. Ejecuta SOLO las tareas de
caracterización sin modificar el código de producción. Si una prueba falla,
informa el problema. Registra el comando y su resultado.
~~~

**Implementación**

~~~text
/openspec-apply-change consultar-tarifa-ticket
~~~

**Gate 3 · Revisión de las pruebas (resumen)**

~~~text
Durante la revisión del Gate 3 encontré métodos duplicados en CalculadoraTarifaTest
y pruebas contradictorias para el error 404. Corrige las pruebas, ejecuta mvn test
y actualiza las tareas pendientes de acuerdo con los resultados.
~~~

## Gate 4 · Verificación manual y archivado

En Postman se verificó GET /api/tickets/{id} con T-001 (5.00), T-002 (15.00),
T-003 (2.00) y T-999 (404 con ProblemDetail).

**Agent · Archivado en OpenSpec**

~~~text
/openspec-archive-change consultar-tarifa-ticket
~~~

Se seleccionó **Sync now** para actualizar las especificaciones vigentes.

## Validación final en PowerShell

~~~powershell
openspec.cmd list
openspec.cmd validate --all
mvn -q test -Dtest=Validador
mvn package
~~~
