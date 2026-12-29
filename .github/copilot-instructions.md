# Instrucciones del repositorio ParkEasy

Microservicio brownfield Spring Boot 3.3, Java 17, arquitectura hexagonal. Calcula importes:
cualquier cambio en tarifas o contratos se revisa antes de implementarlo.

## Reglas
- `domain/` no importa Spring ni Jakarta.
- El contrato de `docs/ENDPOINTS.md` se preserva salvo decision aprobada en un proposal.
- Solo se trabajan los issues CONFIRMADOS de ISSUES.md; la deuda nueva se registra, no se corrige.
- Antes de cambiar comportamiento, pruebas que lo fijen.
- No cambiar nombres de paquetes ni de clases publicas: el Validador del taller depende de ellos.
- Nunca desactivar pruebas para conseguir verde. Comando de pruebas: `mvn test`.
