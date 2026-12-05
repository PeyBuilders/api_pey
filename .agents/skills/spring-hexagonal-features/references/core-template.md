# Plantilla de core, configuración y Docker

Código real. `core` es técnico y compartido y nunca importa features.

## Contenido

1. Main
2. core/exception
3. core/web
4. core/transaction
5. core/security
6. core/config
7. Configuración (.properties, .env.example, pom)
8. Docker

## 1. Main

### `Main.java`

```java
package com.pey.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
```

## 2. core/exception

### `core/exception/BusinessException.java`

```java
package com.pey.api.core.exception;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
```

### `core/exception/ErrorResponse.java`

```java
package com.pey.api.core.exception;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(int status, String message, Map<String, String> errors, Instant timestamp) {
    public static ErrorResponse of(int status, String message) {
        return new ErrorResponse(status, message, null, Instant.now());
    }

    public static ErrorResponse of(int status, String message, Map<String, String> errors) {
        return new ErrorResponse(status, message, errors, Instant.now());
    }
}
```

### `core/exception/GlobalExceptionHandler.java`

```java
package com.pey.api.core.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException ex) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException ex) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(400, ex.getMessage(), ex.getErrors()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        if (ex instanceof org.springframework.web.ErrorResponse springError) {
            return spring(springError);
        }
        log.error("Error no controlado", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    private ResponseEntity<ErrorResponse> spring(org.springframework.web.ErrorResponse ex) {
        int status = ex.getStatusCode().value();
        String detail = ex.getBody().getDetail();
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status, detail != null ? detail : "Petición no válida"));
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ErrorResponse.of(status.value(), message));
    }
}
```

### `core/exception/NotFoundException.java`

```java
package com.pey.api.core.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
```

### `core/exception/UnauthorizedException.java`

```java
package com.pey.api.core.exception;

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
```

### `core/exception/ValidationException.java`

```java
package com.pey.api.core.exception;

import java.util.Map;

public class ValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public ValidationException(Map<String, String> errors) {
        super("Datos inválidos");
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
```

## 3. core/web

### `core/web/RequestReader.java`

```java
package com.pey.api.core.web;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.core.exception.ValidationException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class RequestReader {

    private final Validator validator;

    public <T> T body(ServerRequest request, Class<T> type) throws Exception {
        T body = request.body(type);
        if (body == null) {
            throw new BusinessException("El cuerpo de la petición es obligatorio");
        }
        Set<ConstraintViolation<T>> violations = validator.validate(body);
        if (!violations.isEmpty()) {
            Map<String, String> errors = new LinkedHashMap<>();
            violations.forEach(v -> errors.putIfAbsent(v.getPropertyPath().toString(), v.getMessage()));
            throw new ValidationException(errors);
        }
        return body;
    }

    public Long pathId(ServerRequest request, String name) {
        try {
            return Long.valueOf(request.pathVariable(name));
        } catch (NumberFormatException e) {
            throw new BusinessException("El parámetro '" + name + "' debe ser numérico");
        }
    }

    public Long userId(ServerRequest request) {
        return request.principal()
                .map(Principal::getName)
                .map(Long::valueOf)
                .orElseThrow(() -> new UnauthorizedException("No autenticado"));
    }
}
```

## 4. core/transaction

### `core/transaction/SpringTransactionRunner.java`

```java
package com.pey.api.core.transaction;

import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

@Component
public class SpringTransactionRunner implements TransactionRunner {

    private final TransactionTemplate template;

    public SpringTransactionRunner(PlatformTransactionManager transactionManager) {
        this.template = new TransactionTemplate(transactionManager);
    }

    @Override
    public <T> T run(Supplier<T> action) {
        return template.execute(status -> action.get());
    }
}
```

### `core/transaction/TransactionRunner.java`

```java
package com.pey.api.core.transaction;

import java.util.function.Supplier;

public interface TransactionRunner {
    <T> T run(Supplier<T> action);
}
```

## 5. core/security

### `core/security/Argon2PasswordHasher.java`

```java
package com.pey.api.core.security;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class Argon2PasswordHasher implements PasswordHasher {

    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 32;
    private static final int PARALLELISM = 1;
    private static final int MEMORY_KB = 19 * 1024;
    private static final int ITERATIONS = 2;

    private final Argon2PasswordEncoder encoder =
            new Argon2PasswordEncoder(SALT_LENGTH, HASH_LENGTH, PARALLELISM, MEMORY_KB, ITERATIONS);

    @Override
    public String hash(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String hashedPassword) {
        return encoder.matches(rawPassword, hashedPassword);
    }
}
```

### `core/security/CookieBearerTokenResolver.java`

```java
package com.pey.api.core.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CookieBearerTokenResolver implements BearerTokenResolver {

    private final PublicRouteRegistry publicRoutes;

    @Override
    public String resolve(HttpServletRequest request) {
        if (publicRoutes.isPublic(request.getRequestURI())) {
            return null;
        }
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (SessionCookie.ACCESS.equals(cookie.getName()) && !cookie.getValue().isBlank()) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
```

### `core/security/CookieProperties.java`

```java
package com.pey.api.core.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.cookies")
public record CookieProperties(boolean secure, String sameSite) {
}
```

### `core/security/JsonAuthenticationEntryPoint.java`

```java
package com.pey.api.core.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                {"status":401,"message":"No autenticado","errors":null,"timestamp":"%s"}"""
                .formatted(Instant.now()));
    }
}
```

### `core/security/JwtProperties.java`

```java
package com.pey.api.core.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Duration accessTtl, Duration refreshTtl) {

    public JwtProperties {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret (JWT_SECRET) debe tener al menos 32 caracteres");
        }
    }
}
```

### `core/security/JwtService.java`

```java
package com.pey.api.core.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.pey.api.core.exception.UnauthorizedException;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

@Component
public class JwtService implements TokenIssuer, TokenVerifier {

    private static final String TYPE_CLAIM = "type";
    private static final String ACCESS = "access";
    private static final String REFRESH = "refresh";

    private final SecretKey key;
    private final JwtProperties properties;
    private final JwtEncoder encoder;
    private final JwtDecoder refreshDecoder;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        this.key = new SecretKeySpec(properties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.refreshDecoder = buildDecoder(REFRESH);
    }

    @Override
    public String generateAccessToken(Long userId) {
        return generate(userId, ACCESS, properties.accessTtl());
    }

    @Override
    public String generateRefreshToken(Long userId) {
        return generate(userId, REFRESH, properties.refreshTtl());
    }

    @Override
    public Long parseRefreshToken(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("Sesión no encontrada");
        }
        try {
            return Long.valueOf(refreshDecoder.decode(token).getSubject());
        } catch (JwtException | NumberFormatException e) {
            throw new UnauthorizedException("Sesión inválida o expirada");
        }
    }

    public JwtDecoder accessTokenDecoder() {
        return buildDecoder(ACCESS);
    }

    private String generate(Long userId, String type, Duration ttl) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(userId.toString())
                .issuedAt(now)
                .expiresAt(now.plus(ttl))
                .claim(TYPE_CLAIM, type)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private JwtDecoder buildDecoder(String expectedType) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefault(),
                new JwtClaimValidator<String>(TYPE_CLAIM, expectedType::equals)
        ));
        return decoder;
    }
}
```

### `core/security/PasswordHasher.java`

```java
package com.pey.api.core.security;

public interface PasswordHasher {
    String hash(String rawPassword);

    boolean matches(String rawPassword, String hashedPassword);
}
```

### `core/security/PublicRouteRegistry.java`

```java
package com.pey.api.core.security;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PublicRouteRegistry {

    private final Set<String> paths;

    public PublicRouteRegistry(List<PublicRoutes> routes) {
        this.paths = routes.stream()
                .flatMap(r -> r.paths().stream())
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isPublic(String path) {
        return paths.contains(path);
    }

    public String[] all() {
        return paths.toArray(String[]::new);
    }
}
```

### `core/security/PublicRoutes.java`

```java
package com.pey.api.core.security;

import java.util.Set;

public record PublicRoutes(Set<String> paths) {

    public static PublicRoutes of(String... paths) {
        return new PublicRoutes(Set.of(paths));
    }
}
```

### `core/security/SecurityConfig.java`

```java
package com.pey.api.core.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableConfigurationProperties({JwtProperties.class, CookieProperties.class})
public class SecurityConfig {

    @Bean
    public PublicRoutes corePublicRoutes() {
        return PublicRoutes.of("/error");
    }

    @Bean
    public JwtDecoder accessTokenDecoder(JwtService jwtService) {
        return jwtService.accessTokenDecoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtDecoder accessTokenDecoder,
                                                   CookieBearerTokenResolver tokenResolver,
                                                   PublicRouteRegistry publicRoutes,
                                                   JsonAuthenticationEntryPoint entryPoint) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(publicRoutes.all()).permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .bearerTokenResolver(tokenResolver)
                        .authenticationEntryPoint(entryPoint)
                        .jwt(jwt -> jwt.decoder(accessTokenDecoder)))
                .exceptionHandling(e -> e.authenticationEntryPoint(entryPoint));
        return http.build();
    }
}
```

### `core/security/SessionCookie.java`

```java
package com.pey.api.core.security;

public final class SessionCookie {

    public static final String ACCESS = "access_token";

    private SessionCookie() {
    }
}
```

### `core/security/TokenIssuer.java`

```java
package com.pey.api.core.security;

public interface TokenIssuer {
    String generateAccessToken(Long userId);

    String generateRefreshToken(Long userId);
}
```

### `core/security/TokenVerifier.java`

```java
package com.pey.api.core.security;

public interface TokenVerifier {
    Long parseRefreshToken(String token);
}
```

## 6. core/config

### `core/config/CorsConfig.java`

```java
package com.pey.api.core.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.Duration;
import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") List<String> allowedOrigins) {
        if (allowedOrigins.contains("*")) {
            throw new IllegalStateException("CORS_ORIGINS no puede ser '*' cuando se usan cookies");
        }
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "Accept", "X-Requested-With"));
        config.setAllowCredentials(true);
        config.setMaxAge(Duration.ofHours(1));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
```

## 7. Configuración

### `application.properties`

```properties
spring.application.name=pey_api
spring.config.import=optional:file:.env[.properties]

server.port=${PORT:8080}

spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:pey_db}?createDatabaseIfNotExist=true
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
spring.jpa.show-sql=false

app.cors.allowed-origins=${CORS_ORIGINS:http://localhost:3000,http://localhost:5173}

app.jwt.secret=${JWT_SECRET}
app.jwt.access-ttl=${JWT_ACCESS_TTL:15m}
app.jwt.refresh-ttl=${JWT_REFRESH_TTL:7d}

app.cookies.secure=${COOKIE_SECURE:false}
app.cookies.same-site=${COOKIE_SAME_SITE:Lax}
```

### `.env.example`

```bash
PORT=8080

DB_HOST=localhost
DB_PORT=3307
DB_NAME=pey_db
DB_USER=pey
MYSQL_ROOT_PASSWORD=
DB_PASSWORD=

CORS_ORIGINS=http://localhost:3000,http://localhost:5173

JWT_SECRET=
JWT_ACCESS_TTL=15m
JWT_REFRESH_TTL=7d

COOKIE_SECURE=false
COOKIE_SAME_SITE=Lax
```

### Dependencias de `pom.xml` (Spring Boot 4, Java 21)

```xml
<dependencies>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-validation</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc</artifactId>
		</dependency>

		<!-- Seguridad: filtros, CORS, JWT y Argon2 -->
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-security</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.security</groupId>
			<artifactId>spring-security-oauth2-resource-server</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.security</groupId>
			<artifactId>spring-security-oauth2-jose</artifactId>
		</dependency>
		<dependency>
			<groupId>org.bouncycastle</groupId>
			<artifactId>bcprov-jdk18on</artifactId>
			<version>1.87</version>
		</dependency>

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-devtools</artifactId>
			<scope>runtime</scope>
			<optional>true</optional>
		</dependency>
		<dependency>
			<groupId>com.mysql</groupId>
			<artifactId>mysql-connector-j</artifactId>
			<scope>runtime</scope>
		</dependency>
		<dependency>
			<groupId>org.projectlombok</groupId>
			<artifactId>lombok</artifactId>
			<optional>true</optional>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa-test</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-validation-test</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc-test</artifactId>
			<scope>test</scope>
		</dependency>
	</dependencies>
```

## 8. Docker

### `Dockerfile`

```dockerfile
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline

COPY src src
RUN ./mvnw -q package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app
COPY --from=build /app/target/*.jar app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### `.dockerignore`

```text
target/
.idea/
.vscode/
*.iml
.git/
.env
.env.*
Dockerfile
docker-compose.yml
.claude/
README.md
.agents/
AGENTS.md
CLAUDE.md
```

### `docker-compose.yml`

```yaml
services:
  mysql:
    image: mysql:8.4
    container_name: pey_mysql
    restart: unless-stopped
    environment:
      MYSQL_DATABASE: ${DB_NAME}
      MYSQL_USER: ${DB_USER}
      MYSQL_PASSWORD: ${DB_PASSWORD}
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
    ports:
      - "${DB_PORT}:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD-SHELL", "mysqladmin ping -h localhost -u$$MYSQL_USER -p$$MYSQL_PASSWORD"]
      interval: 5s
      timeout: 5s
      retries: 20

  api:
    build: .
    container_name: pey_api
    restart: unless-stopped
    env_file: .env
    environment:
      DB_HOST: mysql
      DB_PORT: 3306
    ports:
      - "${PORT}:8080"
    depends_on:
      mysql:
        condition: service_healthy

volumes:
  mysql_data:
```

