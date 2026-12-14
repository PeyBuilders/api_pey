---
name: spring-hexagonal-features
description: Reglas de arquitectura del usuario para APIs con Spring Boot (Java) - core + features con Screaming Architecture, hexagonal (domain/application/infrastructure), regla de dependencia estricta, SOLID, DTOs request/response, usecases, routes funcionales (RouterFunction), dependencies con @Bean, mappers, excepciones de dominio, autorización por dueño del recurso, Argon2, cookies HttpOnly, CORS, .env y Docker. Usa esta skill SIEMPRE que trabajes en un proyecto Spring Boot / Java con carpetas core/ y features/, o cuando el usuario pida crear o modificar una feature, un endpoint, un caso de uso, un DTO, un repositorio, una entidad, rutas, dependencias, autenticación, permisos, o revisar arquitectura, regla de dependencia, SRP o SOLID en Java - aunque no mencione la skill ni la palabra "arquitectura".
---

# Arquitectura Spring Boot: core + features hexagonal

Estas son las reglas con las que el usuario construye sus APIs en Spring Boot. Vienen de decisiones que tomó explícitamente; síguelas aunque Spring "normalmente" se haga de otra forma (por ejemplo, aquí NO se usan `@RestController`, `@Service` ni `@Valid`).

El usuario escribe en español y espera respuestas en español. Los mensajes de error de la API también van en español.

## Estructura

```
src/main/java/com/<org>/<proyecto>/
├── Main.java                         Solo arranca la app (@SpringBootApplication)
├── core/                             Técnico y compartido. NUNCA importa features
│   ├── config/                       CorsConfig
│   ├── exception/                    NotFound, Business, Unauthorized, Validation, ErrorResponse, GlobalExceptionHandler
│   ├── security/                     SecurityConfig, puertos (PasswordHasher, TokenIssuer, TokenVerifier) + impl, properties, PublicRoutes
│   ├── transaction/                  TransactionRunner (puerto) + SpringTransactionRunner
│   └── web/                          RequestReader
└── features/                         Screaming: nombres del negocio (payments, wallets, users...)
    └── <feature>/
        ├── domain/
        │   ├── entities/             Modelo + reglas de negocio. Sin setters
        │   ├── exceptions/           Excepciones propias (extienden RuntimeException)
        │   └── repositories/         Interfaces (puertos)
        ├── application/
        │   ├── dto/
        │   │   ├── request/          CreateXRequest, UpdateXRequest, LoginRequest...
        │   │   └── response/         XResponse
        │   ├── services/             Lógica compartida por varios casos de uso (no es caso de uso)
        │   └── usecases/             Un caso de uso por clase con execute()
        └── infrastructure/
            ├── adapters/             XJpaEntity, XJpaRepository, XMapper, MySQLXRepository
            ├── controllers/          Handlers: ServerRequest -> ServerResponse
            ├── dependencies/         XDependencies: construye todo con @Bean
            ├── handlers/             @RestControllerAdvice para las excepciones del dominio de la feature
            └── routes/               XRoutes: RouterFunction (.GET/.POST/.PUT/.DELETE) + PublicRoutes
```

Crea solo las carpetas que la feature necesite (por ejemplo `handlers/` solo si el dominio lanza excepciones propias).

Para el código exacto de cada pieza, lee `references/feature-template.md` (una feature completa) y `references/core-template.md` (el core). Cópialos y adapta nombres; no reinventes la forma.

## Regla de dependencia

Las dependencias apuntan siempre hacia adentro: `infrastructure → application → domain`. Es la regla que el usuario más vigila: si algo la rompe, "está mal" y hay que corregirlo, no justificarlo.

| Capa | Puede importar | No puede importar |
|---|---|---|
| `domain` | Java, Lombok, el `domain` de otra feature | Spring, Jakarta, JPA, `core`, `application`, `infrastructure` |
| `application` | `domain`, `core` (puertos y excepciones Java puras), Jakarta Validation en DTOs, Lombok | Spring (`org.springframework.*`), `infrastructure`, el `application` de otra feature |
| `infrastructure` | Todo lo anterior, Spring, JPA | El `application`/`infrastructure` de otra feature |
| `core` | Spring, librerías | Cualquier feature |

- Entre features solo se depende del `domain` de la otra (sus entidades e interfaces). Si auth necesita devolver un usuario, crea su propio `AuthUserResponse` en vez de importar `UserResponse` de users.
- Sin ciclos entre features.
- Si un caso de uso necesita algo técnico (hash, tokens, transacciones, correo...), define un **puerto** (interfaz) en `core` o en el dominio y la implementación en infraestructura. Nunca uses la clase concreta ni anotaciones de Spring en `application`.
  - Transacciones: `transactionRunner.run(() -> { ... })`, no `@Transactional`.
  - Contraseñas: `PasswordHasher`. Tokens: `TokenIssuer` / `TokenVerifier`.

Verifica siempre con el script (ver "Verificación").

## SOLID aplicado

- **S**: una razón para cambiar por clase. Señales de violación ya vistas: una clase que genera tokens y además es `@Configuration` y guarda TTLs; entidades JPA que también mapean al dominio; controllers que calculan duraciones de cookies; código repetido en varios casos de uso (extráelo a `application/services/`).
- **O**: nada de `if/else` o `switch` sobre un tipo para decidir comportamiento. Usa polimorfismo: enums con método abstracto (`TransactionType.applyTo(wallet, amount)`). Cada feature declara lo suyo (sus rutas públicas con un bean `PublicRoutes`, sus handlers de excepciones) para que agregar una feature no obligue a modificar `core`.
- **L**: las implementaciones respetan el contrato de su puerto.
- **I**: interfaces pequeñas según quién las usa (`TokenIssuer` y `TokenVerifier` separadas aunque las implemente la misma clase).
- **D**: casos de uso dependen de abstracciones; las implementaciones se eligen en `XDependencies`.

## Reglas por capa

### domain
- Entidades con `@Getter @Builder @AllArgsConstructor(access = AccessLevel.PRIVATE)`. **Sin `@Setter`** ni constructor público: los cambios de estado van por métodos con intención (`deposit`, `withdraw`, `refund`, `updateProfile`) que protegen las invariantes.
- Excepciones propias en `domain/exceptions/` extendiendo `RuntimeException`, con su mensaje en español (`InsufficientFundsException` → "Saldo insuficiente").
- Repositorios: interfaces que hablan en términos del dominio (`Optional<Wallet> findByIdForUpdate(Long id)`).

### application
- **DTOs** en `dto/request/` y `dto/response/`. Los requests se nombran por acción: `CreateWalletRequest`, `UpdateUserRequest`, `LoginRequest`. Son `record` con validaciones `jakarta.validation` y mensajes en español. Los responses son `record` con `static XResponse from(X entity)`.
- **Casos de uso** en `usecases/`: una clase por acción, nombre con verbo (`CreatePayment`, `GetWalletById`, `GetMyWallets`), un único método público `execute(...)`, constructor con `@RequiredArgsConstructor`, sin anotaciones de Spring. Si la acción depende de quién la hace, el primer parámetro es el `userId` autenticado: `execute(Long userId, CreatePaymentRequest request)`.
- **Services** en `services/`: lógica que comparten varios casos de uso (`SessionIssuer`, `WalletTransfer`). Públicos, sin Spring.
- Normaliza entradas donde aplique (emails `trim().toLowerCase()`).
- Lanza `NotFoundException`, `BusinessException`, `UnauthorizedException` de `core` para errores de aplicación.

### infrastructure
- **adapters**: `XJpaEntity` (solo la tabla, `@PrePersist` para `createdAt`), `XJpaRepository extends JpaRepository`, `XMapper` (clase `final` con `toEntity`/`toDomain` estáticos), `MySQLXRepository implements XRepository`. Dinero en `BigDecimal` con `precision = 19, scale = 2`; enums con `@Enumerated(EnumType.STRING)`. `JdbcTemplate` se acepta en un `MySQLXRepository` cuando JPA no basta: vistas, `SELECT ... FOR UPDATE`, actualizaciones condicionales o consultas sin entidad.
- **controllers**: clases normales (sin `@RestController`) con métodos `ServerResponse x(ServerRequest request)`. Usan `RequestReader` para `body(request, X.class)` (lee y valida), `pathId(request, "id")` y `userId(request)`. 201 para creaciones, 204 para borrados.
- **routes**: `@Configuration` con un `@Bean RouterFunction<ServerResponse>` usando `route().path("/api/x", r -> r.GET(...).POST(...))`. Si hay rutas públicas, otro `@Bean PublicRoutes`.
- **dependencies**: `@Configuration XDependencies` que construye con `new` y `@Bean`: adaptador → services → casos de uso → controller. Aquí se inyectan los repositorios de otras features. Es el equivalente al `dependencies.go` del usuario.
- **handlers**: `@RestControllerAdvice @Order(Ordered.HIGHEST_PRECEDENCE)` que traduce las excepciones del dominio de esa feature a `ErrorResponse`.

## Seguridad

- **Contraseñas**: Argon2id con `Argon2PasswordEncoder` (requiere `bcprov-jdk18on`), detrás del puerto `PasswordHasher`, con los parámetros mínimos de OWASP como constantes: salt 16, hash 32, paralelismo 1, memoria `19 * 1024` KB, 2 iteraciones. No uses `defaultsForSpringSecurity_v5_8()` (16 MB, por debajo de OWASP). Los hashes antiguos siguen validando porque cada hash guarda sus parámetros. En login, si el email no existe compara contra un hash de relleno para no revelar por tiempo qué emails existen, y responde siempre "Email o contraseña incorrectos".
- **Sesión**: JWT HS256 en **cookies HttpOnly**, nunca en el body. `access_token` (15 min, path `/`) y `refresh_token` (7 días, path solo de auth). Claim `type` para que un refresh no sirva como access. Spring Security como resource server leyendo el token desde la cookie (`CookieBearerTokenResolver`), que ignora las rutas públicas para que un token vencido no bloquee el login.
- **Rutas públicas**: cada feature las declara con un bean `PublicRoutes`; `PublicRouteRegistry` en core las junta. Core no conoce rutas de features.
- **CORS**: orígenes exactos desde `CORS_ORIGINS`, `allowCredentials(true)`, la app falla al arrancar si se configura `*`.
- **Cookies**: `COOKIE_SECURE` (true en producción) y `COOKIE_SAME_SITE` (`Lax`; `None` si front y API están en dominios distintos).
- Respuestas 401 en JSON con el mismo formato que el resto de errores.

## Autorización: cada usuario solo opera lo suyo

Estar autenticado no basta: en una API de dinero, cada caso de uso verifica que el recurso pertenezca a quien hace la petición.

- El `userId` sale **siempre** del token (`reader.userId(request)` en el controller) y se pasa al caso de uso. Nunca del body ni de la URL: un request como `CreateWalletRequest` no tiene `userId`, y las rutas usan `/me` en vez de `/{userId}` (`PUT /api/users/me`, `GET /api/wallets` para "mis wallets").
- La comprobación de dueño es una regla del dominio: la entidad expone `isOwnedBy(userId)` y `ensureOwnedBy(userId)`, que lanza la excepción de "no encontrado" de su feature (`WalletNotFoundException`).
- Si el recurso existe pero no es del usuario, responde **404 igual que si no existiera**; un 403 confirmaría que existe.
- Para recursos que pertenecen a otro recurso (transacciones y pagos cuelgan de wallets), carga el padre y comprueba al dueño del padre. Usa `.filter(...)` sobre el `Optional` para responder el mismo 404 ("Transacción no encontrada", "Pago no encontrado").
- Reglas de negocio de pagos: solo se paga **desde** una wallet propia (a cualquier wallet destino); ver un pago lo permite enviarlo o recibirlo; reembolsar solo lo hace quien **recibió** el pago. `WalletTransfer.move(actorUserId, fromId, toId, amount)` exige que el actor sea dueño de la wallet de origen.
- No expongas listados globales (por ejemplo, todos los usuarios con sus emails) si no hay un rol que lo justifique.

## Configuración y Docker

- Variables en `.env` (en `.gitignore`) cargado con `spring.config.import=optional:file:.env[.properties]`. Mantén un `.env.example` con las mismas claves y secretos vacíos. Sin secretos por defecto en `application.properties` (que falle si falta `JWT_SECRET`). Properties tipadas con `@ConfigurationProperties` records en vez de `@Value` sueltos.
- `Dockerfile` multi-stage (`eclipse-temurin:21-jdk-alpine` para compilar, `21-jre-alpine` para ejecutar) con usuario no-root. `.dockerignore` excluye `.env`.
- `docker-compose.yml` con `mysql` (8.4, volumen, healthcheck) y `api` (`env_file: .env`, `DB_HOST: mysql`, `depends_on: service_healthy`). MySQL expuesto en el host en un puerto distinto al MySQL local (ej. 3307). `DB_USER` no puede ser `root`.

## Proyecto nuevo y limpieza

Al crear o recibir un proyecto recién generado con Spring Initializr, deja solo lo que se usa:

- Borra `HELP.md`, `mvnw.cmd` (el usuario trabaja en Linux), `src/main/resources/static/` y `templates/` (es una API REST, no sirve vistas) y las etiquetas vacías del `pom.xml` (`<url/>`, `<licenses>`, `<developers>`, `<scm>`, `<description/>`).
- El paquete base lleva el nombre real del proyecto (`com.<proyecto>` o `com.<org>.<proyecto>`), nunca el valor por defecto de Initializr (`com.ejemplo`, `com.example`). El `groupId` del `pom.xml` debe coincidir.
- Los paquetes de Java no admiten guiones: si el usuario dice `use-cases`, el paquete es `usecases`. Explícaselo en una línea en vez de cambiarlo en silencio.
- La clase principal se llama `Main` (no `XApplication`) y solo arranca la app: `@SpringBootApplication` + `SpringApplication.run(Main.class, args)`, sin lógica ni `@Bean`.

## Documentación y agentes

- El proyecto tiene un `README.md` con instrucciones: requisitos, configuración del `.env` (tabla de variables), ejecutar con Docker y en local, autenticación (incluido `credentials: "include"` para el frontend), endpoints con ejemplos de JSON, formato de errores y arquitectura. Actualízalo cuando cambien endpoints, variables o estructura.
- Esta skill vive en `.agents/skills/` (la leen Codex y OpenCode) con un enlace simbólico en `.claude/skills/` para Claude Code. El `AGENTS.md` de la raíz resume las reglas para cualquier agente y `CLAUDE.md` solo contiene `@AGENTS.md`. Si cambias una regla aquí, actualiza también el resumen de `AGENTS.md`.

## Estilo de código

- **Una clase por archivo**, sin clases anidadas.
- **Sin comentarios** (ni `//`, ni `/* */`, ni Javadoc). El código se explica con nombres.
- Indentación de 4 espacios, línea en blanco después de la declaración de la clase cuando le siguen campos.
- Lombok `@RequiredArgsConstructor` para inyección por constructor.
- Respuestas de error con `ErrorResponse(status, message, errors, timestamp)`.

## Nombres

| Pieza | Patrón | Ejemplo |
|---|---|---|
| Feature (carpeta) | sustantivo de negocio en plural | `payments`, `wallets` |
| Entidad de dominio | sustantivo singular | `Payment` |
| Excepción de dominio | `<Algo>Exception` que describe la regla | `InsufficientFundsException`, `WalletNotFoundException` |
| Puerto de repositorio | `<Entidad>Repository` (interfaz) | `PaymentRepository` |
| Request | `<Acción><Entidad>Request` | `CreatePaymentRequest`, `UpdateUserRequest`, `LoginRequest` |
| Response | `<Entidad>Response` | `PaymentResponse` |
| Caso de uso | verbo + objeto | `CreatePayment`, `RefundPayment`, `GetMyWallets` |
| Service de aplicación | rol | `WalletTransfer`, `SessionIssuer` |
| Entidad JPA | `<Entidad>JpaEntity` | `PaymentJpaEntity` |
| Spring Data | `<Entidad>JpaRepository` | `PaymentJpaRepository` |
| Mapper | `<Entidad>Mapper` | `PaymentMapper` |
| Adaptador | `MySQL<Entidad>Repository` | `MySQLPaymentRepository` |
| Controller | `<Entidad>Controller` | `PaymentController` |
| Rutas / dependencias / handler | `<Entidad>Routes`, `<Entidad>Dependencies`, `<Entidad>ExceptionHandler` | `PaymentRoutes` |
| Paquetes | minúsculas sin guiones | `usecases`, `dto.request` |

## Sí / No

| Sí | No |
|---|---|
| `RouterFunction` en `routes/` + controllers como clases normales | `@RestController`, `@GetMapping`, `@RequestMapping` |
| `@Bean` en `XDependencies` | `@Service`, `@Component`, `@Repository` en clases de features |
| `reader.body(request, X.class)` | `@Valid` / `@RequestBody` |
| `transactionRunner.run(() -> ...)` | `@Transactional` en casos de uso |
| Puertos (`PasswordHasher`, `TokenIssuer`) | Usar `JwtService` o `Argon2PasswordEncoder` desde `application` |
| Métodos de intención (`withdraw`, `refund`) | `@Setter` o setters públicos en el dominio |
| `XMapper.toDomain/toEntity` | `fromDomain/toDomain` dentro de la entidad JPA |
| Excepción propia en `domain/exceptions/` + handler en la feature | Importar `core.exception` desde `domain` |
| Enum con método abstracto (`type.applyTo(...)`) | `if/else` o `switch` sobre el tipo |
| `userId` del token, rutas `/me` | `userId` en el body o en la URL |
| 404 si el recurso no es del usuario | 403 que revele que existe |
| Cada feature declara `PublicRoutes` | Rutas de features escritas en `core` |
| `AuthUserResponse` propio en auth | Importar `application` de otra feature |
| `BigDecimal` para dinero | `double` / `float` |
| Tokens en cookies HttpOnly | Tokens en el body o en `localStorage` |
| Orígenes CORS exactos | `*` en CORS |
| `@ConfigurationProperties` records | `@Value` sueltos para grupos de propiedades |
| Una clase por archivo, sin comentarios | Clases anidadas, `//`, `/* */`, Javadoc |
| Clase principal `Main` | `XApplication` |

## Flujo para una feature nueva

1. `domain/entities/` → `domain/exceptions/` (si aplica) → `domain/repositories/`
2. `application/dto/request/` y `dto/response/` → `application/usecases/` (y `services/` si hay lógica compartida)
3. `infrastructure/adapters/` (JpaEntity, JpaRepository, Mapper, MySQLRepository)
4. `infrastructure/controllers/` → `infrastructure/dependencies/` → `infrastructure/routes/` (+ `PublicRoutes` si aplica) → `infrastructure/handlers/` (si hay excepciones de dominio)
5. Autorización: decide de quién es cada recurso y aplica las reglas de "Autorización" en cada caso de uso.
6. Verificación (abajo) y actualizar el README (endpoints, permisos y estructura).

## Verificación

Después de cualquier cambio de estructura o código:

1. Compila: `./mvnw -q compile`
2. Audita la arquitectura con el script incluido:
   ```bash
   python3 .agents/skills/spring-hexagonal-features/scripts/check_architecture.py src/main/java
   ```
   Revisa: regla de dependencia y ciclos entre features; `domain` sin Spring/Jakarta/`core` ni setters; `application` sin Spring; anotaciones prohibidas en features (`@RestController`, `@GetMapping`, `@Valid`, `@Service`, `@Component`, `@Repository`, `@Transactional`...); `double`/`float` en features; una clase por archivo; sin comentarios; DTOs en `request/`/`response/` con su sufijo; casos de uso con `execute()`; que exista `Main.java`; paquete sin `ejemplo`/`example`. Sale con código 1 si encuentra violaciones. Lo que no puede comprobar (autorización por dueño, polimorfismo en lugar de `if/else`, tokens en cookies) revísalo tú con la tabla "Sí / No".
3. Si hay Docker, `docker compose up -d --build api` y prueba los endpoints tocados con `curl` (con `-c/-b` para las cookies).

Reporta al usuario qué cambiaste y el resultado real de la verificación; si algo no se pudo probar, dilo.
