# AGENTS.md

Instrucciones para agentes de código (Codex, OpenCode, Claude Code, Cursor, Copilot, etc.) que trabajen en este repositorio.

Responde en español. Los mensajes de error de la API también van en español.

## Proyecto

API REST de pagos. Java 21, Spring Boot 4, Spring Security, JPA, MySQL 8.4, Docker. Paquete base `com.pey.api`.

## Reglas completas

Las reglas de arquitectura están en la skill `.agents/skills/spring-hexagonal-features/`:

- `SKILL.md`: todas las reglas y el porqué de cada una.
- `references/feature-template.md`: código real de una feature completa para copiar la forma.
- `references/core-template.md`: core, configuración y Docker.

**Léelas antes de crear o modificar código.** Si tu herramienta no carga skills automáticamente, abre `SKILL.md` manualmente.

## Resumen de reglas

- **Estructura:** `core/` (técnico y compartido) + `features/<negocio>/` (Screaming Architecture). Cada feature tiene `domain/`, `application/` e `infrastructure/`.
- **Regla de dependencia:** `infrastructure → application → domain`.
  - `domain` no importa Spring, Jakarta, JPA ni `core`.
  - `application` no importa Spring ni `infrastructure`; usa puertos (`PasswordHasher`, `TokenIssuer`, `TokenVerifier`, `TransactionRunner`, repositorios).
  - Entre features solo se depende del `domain` de la otra. Sin ciclos.
  - `core` nunca importa features.
- **SOLID:** una responsabilidad por clase; polimorfismo en lugar de `if/else` sobre tipos; interfaces pequeñas; implementaciones elegidas en `XDependencies`.
- **domain:** entidades con `@Getter @Builder @AllArgsConstructor(access = PRIVATE)`, sin setters, con métodos de intención (`deposit`, `refund`...). Excepciones propias en `domain/exceptions/`.
- **application:**
  - `dto/request/` con nombres por acción (`CreateXRequest`, `UpdateXRequest`) y validaciones Jakarta.
  - `dto/response/` con `XResponse.from(entity)`.
  - `usecases/`: una clase por acción con `execute()`.
  - `services/`: lógica compartida. Sin anotaciones de Spring.
- **infrastructure:**
  - `adapters/`: `XJpaEntity`, `XJpaRepository`, `XMapper`, `MySQLXRepository`.
  - `JdbcTemplate` se acepta en un `MySQLXRepository` cuando JPA no basta: vistas, `SELECT ... FOR UPDATE`, actualizaciones condicionales o consultas sin entidad.
  - `controllers/`: handlers `ServerRequest → ServerResponse` con `RequestReader`.
  - `routes/`: `RouterFunction` + `PublicRoutes` si hay rutas públicas.
  - `dependencies/`: `@Configuration` con `@Bean` que construye todo.
  - `handlers/`: `@RestControllerAdvice` para excepciones del dominio.
- **Seguridad:** Argon2id con parámetros OWASP (19 MB, 2 iteraciones, 1 hilo), JWT en cookies HttpOnly (access + refresh), CORS con orígenes exactos (nunca `*`).
- **Autorización:** el `userId` sale siempre del token y es el primer parámetro de `execute(userId, ...)`; nunca va en el body ni en la URL (rutas `/me`). Cada caso de uso comprueba el dueño con `entity.ensureOwnedBy(userId)`. Si el recurso no es del usuario, responde 404 como si no existiera. Pagos: solo desde wallets propias; reembolsa quien recibió.
- **No usar:** `@RestController`, `@Service`/`@Component` en features, `@Valid`, `@Transactional` en casos de uso, setters en el dominio, `if/else` sobre tipos, `double` para dinero, tokens en el body. La tabla completa de "Sí / No" y la de nombres están en `SKILL.md`.
- **Estilo:** una clase por archivo, sin clases anidadas, **sin comentarios**, 4 espacios.
- **Config:** variables en `.env` (nunca se sube); mantener `.env.example` al día.
- **Proyecto:** paquete con el nombre real del proyecto (nunca `com.ejemplo`), paquetes sin guiones (`usecases`), clase principal `Main` que solo arranca la app, sin restos de Initializr (`HELP.md`, `static/`, `templates/`).
- **Documentación:** mantener `README.md` al día (endpoints, variables, estructura). Si cambia una regla en la skill, actualizar también este archivo.

## Comandos

```bash
./mvnw -q compile                                                              # compilar
python3 .agents/skills/spring-hexagonal-features/scripts/check_architecture.py src/main/java   # verificar arquitectura
docker compose up -d --build                                                   # levantar API + MySQL
docker compose logs -f api                                                     # logs
```

Antes de dar por terminado un cambio: compila, ejecuta el verificador de arquitectura (debe decir `OK: sin violaciones`) y prueba los endpoints tocados.
