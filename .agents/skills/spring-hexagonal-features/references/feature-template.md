# Plantilla de feature

Código real de un proyecto que sigue la skill (paquete base `com.pey.api`). Úsalo como molde: copia la forma y cambia nombres. `wallets` es la feature de referencia completa; al final hay piezas de otras features que muestran casos especiales.

## Contenido

1. Feature completa: wallets (incluye autorización por dueño)
2. Recurso hijo con autorización y transacción (transactions)
3. Pagos: service compartido, autorización de origen/destino y reembolso (payments)
4. Rutas públicas y cookies (auth)
5. Recursos del propio usuario con /me (users)

## 1. Feature completa: wallets

### `features/wallets/domain/entities/Wallet.java`

```java
package com.pey.api.features.wallets.domain.entities;

import com.pey.api.features.wallets.domain.exceptions.InsufficientFundsException;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Wallet {

    private Long id;
    private Long userId;
    private BigDecimal balance;
    private String currency;
    private LocalDateTime createdAt;

    public boolean isOwnedBy(Long ownerId) {
        return userId.equals(ownerId);
    }

    public void ensureOwnedBy(Long ownerId) {
        if (!isOwnedBy(ownerId)) {
            throw new WalletNotFoundException();
        }
    }

    public void deposit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }
        balance = balance.subtract(amount);
    }
}
```

### `features/wallets/domain/exceptions/InsufficientFundsException.java`

```java
package com.pey.api.features.wallets.domain.exceptions;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException() {
        super("Saldo insuficiente");
    }
}
```

### `features/wallets/domain/exceptions/WalletNotFoundException.java`

```java
package com.pey.api.features.wallets.domain.exceptions;

public class WalletNotFoundException extends RuntimeException {
    public WalletNotFoundException() {
        super("Wallet no encontrada");
    }
}
```

### `features/wallets/domain/repositories/WalletRepository.java`

```java
package com.pey.api.features.wallets.domain.repositories;

import com.pey.api.features.wallets.domain.entities.Wallet;

import java.util.List;
import java.util.Optional;

public interface WalletRepository {
    Wallet save(Wallet wallet);

    Optional<Wallet> findById(Long id);

    Optional<Wallet> findByIdForUpdate(Long id);

    List<Wallet> findByUserId(Long userId);
}
```

### `features/wallets/application/dto/request/CreateWalletRequest.java`

```java
package com.pey.api.features.wallets.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWalletRequest(
        @NotBlank(message = "La moneda es obligatoria")
        @Size(min = 3, max = 3, message = "La moneda debe tener 3 letras (ej: MXN)")
        String currency
) {
}
```

### `features/wallets/application/dto/response/WalletResponse.java`

```java
package com.pey.api.features.wallets.application.dto.response;

import com.pey.api.features.wallets.domain.entities.Wallet;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletResponse(Long id, Long userId, BigDecimal balance, String currency, LocalDateTime createdAt) {
    public static WalletResponse from(Wallet wallet) {
        return new WalletResponse(wallet.getId(), wallet.getUserId(), wallet.getBalance(),
                wallet.getCurrency(), wallet.getCreatedAt());
    }
}
```

### `features/wallets/application/usecases/CreateWallet.java`

```java
package com.pey.api.features.wallets.application.usecases;

import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.features.wallets.application.dto.request.CreateWalletRequest;
import com.pey.api.features.wallets.application.dto.response.WalletResponse;
import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class CreateWallet {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    public WalletResponse execute(Long userId, CreateWalletRequest request) {
        if (!userRepository.existsById(userId)) {
            throw new UnauthorizedException("Sesión inválida");
        }
        Wallet wallet = Wallet.builder()
                .userId(userId)
                .currency(request.currency().trim().toUpperCase())
                .balance(BigDecimal.ZERO)
                .build();
        return WalletResponse.from(walletRepository.save(wallet));
    }
}
```

### `features/wallets/application/usecases/GetWalletById.java`

```java
package com.pey.api.features.wallets.application.usecases;

import com.pey.api.features.wallets.application.dto.response.WalletResponse;
import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetWalletById {

    private final WalletRepository walletRepository;

    public WalletResponse execute(Long userId, Long walletId) {
        Wallet wallet = walletRepository.findById(walletId).orElseThrow(WalletNotFoundException::new);
        wallet.ensureOwnedBy(userId);
        return WalletResponse.from(wallet);
    }
}
```

### `features/wallets/application/usecases/GetMyWallets.java`

```java
package com.pey.api.features.wallets.application.usecases;

import com.pey.api.features.wallets.application.dto.response.WalletResponse;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetMyWallets {

    private final WalletRepository walletRepository;

    public List<WalletResponse> execute(Long userId) {
        return walletRepository.findByUserId(userId).stream()
                .map(WalletResponse::from)
                .toList();
    }
}
```

### `features/wallets/infrastructure/adapters/WalletJpaEntity.java`

```java
package com.pey.api.features.wallets.infrastructure.adapters;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallets")
@Getter
@Setter
@NoArgsConstructor
public class WalletJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```

### `features/wallets/infrastructure/adapters/WalletJpaRepository.java`

```java
package com.pey.api.features.wallets.infrastructure.adapters;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface WalletJpaRepository extends JpaRepository<WalletJpaEntity, Long> {
    List<WalletJpaEntity> findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM WalletJpaEntity w WHERE w.id = :id")
    Optional<WalletJpaEntity> findByIdForUpdate(Long id);
}
```

### `features/wallets/infrastructure/adapters/WalletMapper.java`

```java
package com.pey.api.features.wallets.infrastructure.adapters;

import com.pey.api.features.wallets.domain.entities.Wallet;

public final class WalletMapper {

    private WalletMapper() {
    }

    public static WalletJpaEntity toEntity(Wallet wallet) {
        WalletJpaEntity entity = new WalletJpaEntity();
        entity.setId(wallet.getId());
        entity.setUserId(wallet.getUserId());
        entity.setBalance(wallet.getBalance());
        entity.setCurrency(wallet.getCurrency());
        entity.setCreatedAt(wallet.getCreatedAt());
        return entity;
    }

    public static Wallet toDomain(WalletJpaEntity entity) {
        return Wallet.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .balance(entity.getBalance())
                .currency(entity.getCurrency())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
```

### `features/wallets/infrastructure/adapters/MySQLWalletRepository.java`

```java
package com.pey.api.features.wallets.infrastructure.adapters;

import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLWalletRepository implements WalletRepository {

    private final WalletJpaRepository jpaRepository;

    @Override
    public Wallet save(Wallet wallet) {
        return WalletMapper.toDomain(jpaRepository.save(WalletMapper.toEntity(wallet)));
    }

    @Override
    public Optional<Wallet> findById(Long id) {
        return jpaRepository.findById(id).map(WalletMapper::toDomain);
    }

    @Override
    public Optional<Wallet> findByIdForUpdate(Long id) {
        return jpaRepository.findByIdForUpdate(id).map(WalletMapper::toDomain);
    }

    @Override
    public List<Wallet> findByUserId(Long userId) {
        return jpaRepository.findByUserId(userId).stream().map(WalletMapper::toDomain).toList();
    }
}
```

### `features/wallets/infrastructure/controllers/WalletController.java`

```java
package com.pey.api.features.wallets.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.wallets.application.dto.request.CreateWalletRequest;
import com.pey.api.features.wallets.application.usecases.CreateWallet;
import com.pey.api.features.wallets.application.usecases.GetMyWallets;
import com.pey.api.features.wallets.application.usecases.GetWalletById;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class WalletController {

    private final CreateWallet createWallet;
    private final GetWalletById getWalletById;
    private final GetMyWallets getMyWallets;
    private final RequestReader reader;

    public ServerResponse create(ServerRequest request) throws Exception {
        CreateWalletRequest body = reader.body(request, CreateWalletRequest.class);
        return ServerResponse.status(HttpStatus.CREATED).body(createWallet.execute(reader.userId(request), body));
    }

    public ServerResponse getMine(ServerRequest request) {
        return ServerResponse.ok().body(getMyWallets.execute(reader.userId(request)));
    }

    public ServerResponse getById(ServerRequest request) {
        return ServerResponse.ok().body(getWalletById.execute(reader.userId(request), reader.pathId(request, "id")));
    }
}
```

### `features/wallets/infrastructure/dependencies/WalletDependencies.java`

```java
package com.pey.api.features.wallets.infrastructure.dependencies;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.users.domain.repositories.UserRepository;
import com.pey.api.features.wallets.application.usecases.CreateWallet;
import com.pey.api.features.wallets.application.usecases.GetWalletById;
import com.pey.api.features.wallets.application.usecases.GetMyWallets;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import com.pey.api.features.wallets.infrastructure.adapters.MySQLWalletRepository;
import com.pey.api.features.wallets.infrastructure.adapters.WalletJpaRepository;
import com.pey.api.features.wallets.infrastructure.controllers.WalletController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WalletDependencies {

    @Bean
    public WalletRepository walletRepository(WalletJpaRepository jpaRepository) {
        return new MySQLWalletRepository(jpaRepository);
    }

    @Bean
    public CreateWallet createWallet(WalletRepository walletRepository, UserRepository userRepository) {
        return new CreateWallet(walletRepository, userRepository);
    }

    @Bean
    public GetWalletById getWalletById(WalletRepository walletRepository) {
        return new GetWalletById(walletRepository);
    }

    @Bean
    public GetMyWallets getMyWallets(WalletRepository walletRepository) {
        return new GetMyWallets(walletRepository);
    }

    @Bean
    public WalletController walletController(CreateWallet createWallet, GetWalletById getWalletById,
                                             GetMyWallets getMyWallets, RequestReader reader) {
        return new WalletController(createWallet, getWalletById, getMyWallets, reader);
    }
}
```

### `features/wallets/infrastructure/routes/WalletRoutes.java`

```java
package com.pey.api.features.wallets.infrastructure.routes;

import com.pey.api.features.wallets.infrastructure.controllers.WalletController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class WalletRoutes {

    @Bean
    public RouterFunction<ServerResponse> walletRouter(WalletController controller) {
        return route()
                .path("/api/wallets", r -> r
                        .POST("", controller::create)
                        .GET("", controller::getMine)
                        .GET("/{id}", controller::getById))
                .build();
    }
}
```

### `features/wallets/infrastructure/handlers/WalletExceptionHandler.java`

```java
package com.pey.api.features.wallets.infrastructure.handlers;

import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.wallets.domain.exceptions.InsufficientFundsException;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class WalletExceptionHandler {

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientFunds(InsufficientFundsException ex) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(400, ex.getMessage()));
    }

    @ExceptionHandler(WalletNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleWalletNotFound(WalletNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of(404, ex.getMessage()));
    }
}
```

## 2. Recurso hijo con autorización y transacción (transactions)

La transacción pertenece a una wallet: se comprueba el dueño de la wallet. `TransactionRunner` en lugar de `@Transactional`. Enum polimórfico en lugar de `if/else`.

### `features/transactions/domain/entities/TransactionType.java`

```java
package com.pey.api.features.transactions.domain.entities;

import com.pey.api.features.wallets.domain.entities.Wallet;

import java.math.BigDecimal;

public enum TransactionType {

    DEPOSIT {
        @Override
        public void applyTo(Wallet wallet, BigDecimal amount) {
            wallet.deposit(amount);
        }
    },

    WITHDRAWAL {
        @Override
        public void applyTo(Wallet wallet, BigDecimal amount) {
            wallet.withdraw(amount);
        }
    };

    public abstract void applyTo(Wallet wallet, BigDecimal amount);
}
```

### `features/transactions/application/usecases/CreateTransaction.java`

```java
package com.pey.api.features.transactions.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.transactions.application.dto.request.CreateTransactionRequest;
import com.pey.api.features.transactions.application.dto.response.TransactionResponse;
import com.pey.api.features.transactions.domain.entities.Transaction;
import com.pey.api.features.transactions.domain.repositories.TransactionRepository;
import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateTransaction {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final TransactionRunner transactionRunner;

    public TransactionResponse execute(Long userId, CreateTransactionRequest request) {
        return transactionRunner.run(() -> {
            Wallet wallet = walletRepository.findByIdForUpdate(request.walletId())
                    .orElseThrow(WalletNotFoundException::new);
            wallet.ensureOwnedBy(userId);

            request.type().applyTo(wallet, request.amount());
            walletRepository.save(wallet);

            Transaction transaction = Transaction.builder()
                    .walletId(wallet.getId())
                    .type(request.type())
                    .amount(request.amount())
                    .description(request.description())
                    .build();
            return TransactionResponse.from(transactionRepository.save(transaction));
        });
    }
}
```

### `features/transactions/application/usecases/GetTransactionById.java`

```java
package com.pey.api.features.transactions.application.usecases;

import com.pey.api.core.exception.NotFoundException;
import com.pey.api.features.transactions.application.dto.response.TransactionResponse;
import com.pey.api.features.transactions.domain.entities.Transaction;
import com.pey.api.features.transactions.domain.repositories.TransactionRepository;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetTransactionById {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public TransactionResponse execute(Long userId, Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .filter(t -> walletRepository.findById(t.getWalletId())
                        .map(wallet -> wallet.isOwnedBy(userId))
                        .orElse(false))
                .orElseThrow(() -> new NotFoundException("Transacción no encontrada"));
        return TransactionResponse.from(transaction);
    }
}
```

### `features/transactions/application/usecases/GetTransactionsByWallet.java`

```java
package com.pey.api.features.transactions.application.usecases;

import com.pey.api.features.transactions.application.dto.response.TransactionResponse;
import com.pey.api.features.transactions.domain.repositories.TransactionRepository;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetTransactionsByWallet {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public List<TransactionResponse> execute(Long userId, Long walletId) {
        walletRepository.findById(walletId)
                .orElseThrow(WalletNotFoundException::new)
                .ensureOwnedBy(userId);
        return transactionRepository.findByWalletId(walletId).stream()
                .map(TransactionResponse::from)
                .toList();
    }
}
```

### `features/transactions/infrastructure/dependencies/TransactionDependencies.java`

```java
package com.pey.api.features.transactions.infrastructure.dependencies;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import com.pey.api.features.transactions.application.usecases.CreateTransaction;
import com.pey.api.features.transactions.application.usecases.GetTransactionById;
import com.pey.api.features.transactions.application.usecases.GetTransactionsByWallet;
import com.pey.api.features.transactions.domain.repositories.TransactionRepository;
import com.pey.api.features.transactions.infrastructure.adapters.MySQLTransactionRepository;
import com.pey.api.features.transactions.infrastructure.adapters.TransactionJpaRepository;
import com.pey.api.features.transactions.infrastructure.controllers.TransactionController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionDependencies {

    @Bean
    public TransactionRepository transactionRepository(TransactionJpaRepository jpaRepository) {
        return new MySQLTransactionRepository(jpaRepository);
    }

    @Bean
    public CreateTransaction createTransaction(TransactionRepository transactionRepository,
                                               WalletRepository walletRepository,
                                               TransactionRunner transactionRunner) {
        return new CreateTransaction(transactionRepository, walletRepository, transactionRunner);
    }

    @Bean
    public GetTransactionById getTransactionById(TransactionRepository transactionRepository,
                                                 WalletRepository walletRepository) {
        return new GetTransactionById(transactionRepository, walletRepository);
    }

    @Bean
    public GetTransactionsByWallet getTransactionsByWallet(TransactionRepository transactionRepository,
                                                           WalletRepository walletRepository) {
        return new GetTransactionsByWallet(transactionRepository, walletRepository);
    }

    @Bean
    public TransactionController transactionController(CreateTransaction createTransaction,
                                                       GetTransactionById getTransactionById,
                                                       GetTransactionsByWallet getTransactionsByWallet,
                                                       RequestReader reader) {
        return new TransactionController(createTransaction, getTransactionById, getTransactionsByWallet, reader);
    }
}
```

## 3. Pagos (payments)

`WalletTransfer` en `services/` porque lo usan `CreatePayment` y `RefundPayment`; bloquea las wallets en orden de id (evita deadlocks) y exige que el actor sea dueño de la wallet de origen.

### `features/payments/application/services/WalletTransfer.java`

```java
package com.pey.api.features.payments.application.services;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.features.wallets.domain.entities.Wallet;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class WalletTransfer {

    private final WalletRepository walletRepository;

    public void move(Long actorUserId, Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new BusinessException("La wallet de origen y destino no pueden ser la misma");
        }

        Wallet first = lock(Math.min(fromId, toId));
        Wallet second = lock(Math.max(fromId, toId));
        Wallet from = first.getId().equals(fromId) ? first : second;
        Wallet to = from == first ? second : first;

        from.ensureOwnedBy(actorUserId);
        if (!from.getCurrency().equals(to.getCurrency())) {
            throw new BusinessException("Las wallets deben tener la misma moneda");
        }

        from.withdraw(amount);
        to.deposit(amount);
        walletRepository.save(from);
        walletRepository.save(to);
    }

    private Wallet lock(Long id) {
        return walletRepository.findByIdForUpdate(id).orElseThrow(WalletNotFoundException::new);
    }
}
```

### `features/payments/application/usecases/CreatePayment.java`

```java
package com.pey.api.features.payments.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.payments.application.dto.request.CreatePaymentRequest;
import com.pey.api.features.payments.application.dto.response.PaymentResponse;
import com.pey.api.features.payments.application.services.WalletTransfer;
import com.pey.api.features.payments.domain.entities.Payment;
import com.pey.api.features.payments.domain.entities.PaymentStatus;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreatePayment {

    private final PaymentRepository paymentRepository;
    private final WalletTransfer walletTransfer;
    private final TransactionRunner transactionRunner;

    public PaymentResponse execute(Long userId, CreatePaymentRequest request) {
        return transactionRunner.run(() -> {
            walletTransfer.move(userId, request.fromWalletId(), request.toWalletId(), request.amount());

            Payment payment = Payment.builder()
                    .fromWalletId(request.fromWalletId())
                    .toWalletId(request.toWalletId())
                    .amount(request.amount())
                    .concept(request.concept())
                    .status(PaymentStatus.COMPLETED)
                    .build();
            return PaymentResponse.from(paymentRepository.save(payment));
        });
    }
}
```

### `features/payments/application/usecases/RefundPayment.java`

```java
package com.pey.api.features.payments.application.usecases;

import com.pey.api.core.exception.NotFoundException;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.payments.application.dto.response.PaymentResponse;
import com.pey.api.features.payments.application.services.WalletTransfer;
import com.pey.api.features.payments.domain.entities.Payment;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RefundPayment {

    private final PaymentRepository paymentRepository;
    private final WalletRepository walletRepository;
    private final WalletTransfer walletTransfer;
    private final TransactionRunner transactionRunner;

    public PaymentResponse execute(Long userId, Long paymentId) {
        return transactionRunner.run(() -> {
            Payment payment = paymentRepository.findById(paymentId)
                    .filter(p -> walletRepository.findById(p.getToWalletId())
                            .map(wallet -> wallet.isOwnedBy(userId))
                            .orElse(false))
                    .orElseThrow(() -> new NotFoundException("Pago no encontrado"));

            payment.refund();
            walletTransfer.move(userId, payment.getToWalletId(), payment.getFromWalletId(), payment.getAmount());
            return PaymentResponse.from(paymentRepository.save(payment));
        });
    }
}
```

### `features/payments/application/usecases/GetPaymentById.java`

```java
package com.pey.api.features.payments.application.usecases;

import com.pey.api.core.exception.NotFoundException;
import com.pey.api.features.payments.application.dto.response.PaymentResponse;
import com.pey.api.features.payments.domain.entities.Payment;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetPaymentById {

    private final PaymentRepository paymentRepository;
    private final WalletRepository walletRepository;

    public PaymentResponse execute(Long userId, Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .filter(p -> ownsWallet(userId, p.getFromWalletId()) || ownsWallet(userId, p.getToWalletId()))
                .orElseThrow(() -> new NotFoundException("Pago no encontrado"));
        return PaymentResponse.from(payment);
    }

    private boolean ownsWallet(Long userId, Long walletId) {
        return walletRepository.findById(walletId)
                .map(wallet -> wallet.isOwnedBy(userId))
                .orElse(false);
    }
}
```

### `features/payments/domain/entities/Payment.java`

```java
package com.pey.api.features.payments.domain.entities;

import com.pey.api.features.payments.domain.exceptions.PaymentAlreadyRefundedException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Payment {

    private Long id;
    private Long fromWalletId;
    private Long toWalletId;
    private BigDecimal amount;
    private String concept;
    private PaymentStatus status;
    private LocalDateTime createdAt;

    public void refund() {
        if (status == PaymentStatus.REFUNDED) {
            throw new PaymentAlreadyRefundedException();
        }
        status = PaymentStatus.REFUNDED;
    }
}
```

### `features/payments/infrastructure/controllers/PaymentController.java`

```java
package com.pey.api.features.payments.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.payments.application.dto.request.CreatePaymentRequest;
import com.pey.api.features.payments.application.usecases.CreatePayment;
import com.pey.api.features.payments.application.usecases.GetPaymentById;
import com.pey.api.features.payments.application.usecases.GetPaymentsByWallet;
import com.pey.api.features.payments.application.usecases.RefundPayment;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class PaymentController {

    private final CreatePayment createPayment;
    private final GetPaymentById getPaymentById;
    private final GetPaymentsByWallet getPaymentsByWallet;
    private final RefundPayment refundPayment;
    private final RequestReader reader;

    public ServerResponse create(ServerRequest request) throws Exception {
        CreatePaymentRequest body = reader.body(request, CreatePaymentRequest.class);
        return ServerResponse.status(HttpStatus.CREATED).body(createPayment.execute(reader.userId(request), body));
    }

    public ServerResponse getById(ServerRequest request) {
        return ServerResponse.ok().body(getPaymentById.execute(reader.userId(request), reader.pathId(request, "id")));
    }

    public ServerResponse getByWallet(ServerRequest request) {
        return ServerResponse.ok().body(getPaymentsByWallet.execute(reader.userId(request), reader.pathId(request, "walletId")));
    }

    public ServerResponse refund(ServerRequest request) {
        return ServerResponse.ok().body(refundPayment.execute(reader.userId(request), reader.pathId(request, "id")));
    }
}
```

### `features/payments/infrastructure/dependencies/PaymentDependencies.java`

```java
package com.pey.api.features.payments.infrastructure.dependencies;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.wallets.domain.repositories.WalletRepository;
import com.pey.api.features.payments.application.usecases.CreatePayment;
import com.pey.api.features.payments.application.usecases.GetPaymentById;
import com.pey.api.features.payments.application.usecases.GetPaymentsByWallet;
import com.pey.api.features.payments.application.usecases.RefundPayment;
import com.pey.api.features.payments.application.services.WalletTransfer;
import com.pey.api.features.payments.domain.repositories.PaymentRepository;
import com.pey.api.features.payments.infrastructure.adapters.MySQLPaymentRepository;
import com.pey.api.features.payments.infrastructure.adapters.PaymentJpaRepository;
import com.pey.api.features.payments.infrastructure.controllers.PaymentController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentDependencies {

    @Bean
    public PaymentRepository paymentRepository(PaymentJpaRepository jpaRepository) {
        return new MySQLPaymentRepository(jpaRepository);
    }

    @Bean
    public WalletTransfer walletTransfer(WalletRepository walletRepository) {
        return new WalletTransfer(walletRepository);
    }

    @Bean
    public CreatePayment createPayment(PaymentRepository paymentRepository, WalletTransfer walletTransfer,
                                       TransactionRunner transactionRunner) {
        return new CreatePayment(paymentRepository, walletTransfer, transactionRunner);
    }

    @Bean
    public RefundPayment refundPayment(PaymentRepository paymentRepository, WalletRepository walletRepository,
                                       WalletTransfer walletTransfer, TransactionRunner transactionRunner) {
        return new RefundPayment(paymentRepository, walletRepository, walletTransfer, transactionRunner);
    }

    @Bean
    public GetPaymentById getPaymentById(PaymentRepository paymentRepository, WalletRepository walletRepository) {
        return new GetPaymentById(paymentRepository, walletRepository);
    }

    @Bean
    public GetPaymentsByWallet getPaymentsByWallet(PaymentRepository paymentRepository,
                                                   WalletRepository walletRepository) {
        return new GetPaymentsByWallet(paymentRepository, walletRepository);
    }

    @Bean
    public PaymentController paymentController(CreatePayment createPayment, GetPaymentById getPaymentById,
                                               GetPaymentsByWallet getPaymentsByWallet,
                                               RefundPayment refundPayment, RequestReader reader) {
        return new PaymentController(createPayment, getPaymentById, getPaymentsByWallet, refundPayment, reader);
    }
}
```

## 4. Rutas públicas y cookies (auth)

La feature declara sus rutas públicas con `PublicRoutes`; las cookies de sesión viven en la feature y reciben el path desde las rutas.

### `features/auth/infrastructure/routes/AuthRoutes.java`

```java
package com.pey.api.features.auth.infrastructure.routes;

import com.pey.api.core.security.PublicRoutes;
import com.pey.api.features.auth.infrastructure.controllers.AuthController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class AuthRoutes {

    public static final String BASE = "/api/auth";
    private static final String REGISTER = "/register";
    private static final String LOGIN = "/login";
    private static final String REFRESH = "/refresh";
    private static final String LOGOUT = "/logout";
    private static final String ME = "/me";

    @Bean
    public RouterFunction<ServerResponse> authRouter(AuthController controller) {
        return route()
                .path(BASE, r -> r
                        .POST(REGISTER, controller::register)
                        .POST(LOGIN, controller::login)
                        .POST(REFRESH, controller::refresh)
                        .POST(LOGOUT, controller::logout)
                        .GET(ME, controller::me))
                .build();
    }

    @Bean
    public PublicRoutes authPublicRoutes() {
        return PublicRoutes.of(BASE + REGISTER, BASE + LOGIN, BASE + REFRESH, BASE + LOGOUT);
    }
}
```

### `features/auth/infrastructure/cookies/AuthCookies.java`

```java
package com.pey.api.features.auth.infrastructure.cookies;

import com.pey.api.core.security.CookieProperties;
import com.pey.api.core.security.JwtProperties;
import com.pey.api.core.security.SessionCookie;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

public class AuthCookies {

    public static final String REFRESH_COOKIE = "refresh_token";

    private final CookieProperties cookieProperties;
    private final JwtProperties jwtProperties;
    private final String refreshPath;

    public AuthCookies(CookieProperties cookieProperties, JwtProperties jwtProperties, String refreshPath) {
        this.cookieProperties = cookieProperties;
        this.jwtProperties = jwtProperties;
        this.refreshPath = refreshPath;
    }

    public ResponseCookie access(String token) {
        return build(SessionCookie.ACCESS, token, "/", jwtProperties.accessTtl());
    }

    public ResponseCookie refresh(String token) {
        return build(REFRESH_COOKIE, token, refreshPath, jwtProperties.refreshTtl());
    }

    public ResponseCookie clearAccess() {
        return build(SessionCookie.ACCESS, "", "/", Duration.ZERO);
    }

    public ResponseCookie clearRefresh() {
        return build(REFRESH_COOKIE, "", refreshPath, Duration.ZERO);
    }

    private ResponseCookie build(String name, String value, String path, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(cookieProperties.secure())
                .sameSite(cookieProperties.sameSite())
                .path(path)
                .maxAge(maxAge)
                .build();
    }
}
```

### `features/auth/infrastructure/controllers/AuthController.java`

```java
package com.pey.api.features.auth.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.auth.application.dto.response.AuthResult;
import com.pey.api.features.auth.application.dto.request.LoginRequest;
import com.pey.api.features.auth.application.dto.request.RegisterRequest;
import com.pey.api.features.auth.application.usecases.GetCurrentUser;
import com.pey.api.features.auth.application.usecases.Login;
import com.pey.api.features.auth.application.usecases.RefreshSession;
import com.pey.api.features.auth.application.usecases.Register;
import com.pey.api.features.auth.infrastructure.cookies.AuthCookies;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class AuthController {

    private final Register register;
    private final Login login;
    private final RefreshSession refreshSession;
    private final GetCurrentUser getCurrentUser;
    private final AuthCookies authCookies;
    private final RequestReader reader;

    public ServerResponse register(ServerRequest request) throws Exception {
        RegisterRequest body = reader.body(request, RegisterRequest.class);
        return withSession(HttpStatus.CREATED, register.execute(body));
    }

    public ServerResponse login(ServerRequest request) throws Exception {
        LoginRequest body = reader.body(request, LoginRequest.class);
        return withSession(HttpStatus.OK, login.execute(body));
    }

    public ServerResponse refresh(ServerRequest request) {
        Cookie cookie = request.cookies().getFirst(AuthCookies.REFRESH_COOKIE);
        String refreshToken = cookie != null ? cookie.getValue() : null;
        return withSession(HttpStatus.OK, refreshSession.execute(refreshToken));
    }

    public ServerResponse logout(ServerRequest request) {
        return ServerResponse.noContent()
                .header(HttpHeaders.SET_COOKIE, authCookies.clearAccess().toString())
                .header(HttpHeaders.SET_COOKIE, authCookies.clearRefresh().toString())
                .build();
    }

    public ServerResponse me(ServerRequest request) {
        return ServerResponse.ok().body(getCurrentUser.execute(reader.userId(request)));
    }

    private ServerResponse withSession(HttpStatus status, AuthResult result) {
        return ServerResponse.status(status)
                .header(HttpHeaders.SET_COOKIE,
                        authCookies.access(result.accessToken()).toString())
                .header(HttpHeaders.SET_COOKIE,
                        authCookies.refresh(result.refreshToken()).toString())
                .body(result.user());
    }
}
```

### `features/auth/infrastructure/dependencies/AuthDependencies.java`

```java
package com.pey.api.features.auth.infrastructure.dependencies;

import com.pey.api.core.security.CookieProperties;
import com.pey.api.core.security.JwtProperties;
import com.pey.api.core.security.PasswordHasher;
import com.pey.api.core.security.TokenIssuer;
import com.pey.api.core.security.TokenVerifier;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.auth.application.services.SessionIssuer;
import com.pey.api.features.auth.application.usecases.GetCurrentUser;
import com.pey.api.features.auth.application.usecases.Login;
import com.pey.api.features.auth.application.usecases.RefreshSession;
import com.pey.api.features.auth.application.usecases.Register;
import com.pey.api.features.auth.infrastructure.controllers.AuthController;
import com.pey.api.features.auth.infrastructure.cookies.AuthCookies;
import com.pey.api.features.auth.infrastructure.routes.AuthRoutes;
import com.pey.api.features.users.domain.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthDependencies {

    @Bean
    public SessionIssuer sessionIssuer(TokenIssuer tokenIssuer) {
        return new SessionIssuer(tokenIssuer);
    }

    @Bean
    public Register register(UserRepository userRepository, PasswordHasher passwordHasher,
                             SessionIssuer sessionIssuer) {
        return new Register(userRepository, passwordHasher, sessionIssuer);
    }

    @Bean
    public Login login(UserRepository userRepository, PasswordHasher passwordHasher, SessionIssuer sessionIssuer) {
        return new Login(userRepository, passwordHasher, sessionIssuer);
    }

    @Bean
    public RefreshSession refreshSession(UserRepository userRepository, TokenVerifier tokenVerifier,
                                         SessionIssuer sessionIssuer) {
        return new RefreshSession(userRepository, tokenVerifier, sessionIssuer);
    }

    @Bean
    public GetCurrentUser getCurrentUser(UserRepository userRepository) {
        return new GetCurrentUser(userRepository);
    }

    @Bean
    public AuthCookies authCookies(CookieProperties cookieProperties, JwtProperties jwtProperties) {
        return new AuthCookies(cookieProperties, jwtProperties, AuthRoutes.BASE);
    }

    @Bean
    public AuthController authController(Register register, Login login, RefreshSession refreshSession,
                                         GetCurrentUser getCurrentUser, AuthCookies authCookies,
                                         RequestReader reader) {
        return new AuthController(register, login, refreshSession, getCurrentUser, authCookies, reader);
    }
}
```

### `features/auth/application/services/SessionIssuer.java`

```java
package com.pey.api.features.auth.application.services;

import com.pey.api.core.security.TokenIssuer;
import com.pey.api.features.auth.application.dto.response.AuthResult;
import com.pey.api.features.auth.application.dto.response.AuthUserResponse;
import com.pey.api.features.users.domain.entities.User;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SessionIssuer {

    private final TokenIssuer tokenIssuer;

    public AuthResult issue(User user) {
        return new AuthResult(
                AuthUserResponse.from(user),
                tokenIssuer.generateAccessToken(user.getId()),
                tokenIssuer.generateRefreshToken(user.getId()));
    }
}
```

### `features/auth/application/usecases/Login.java`

```java
package com.pey.api.features.auth.application.usecases;

import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.core.security.PasswordHasher;
import com.pey.api.features.auth.application.dto.response.AuthResult;
import com.pey.api.features.auth.application.dto.request.LoginRequest;
import com.pey.api.features.auth.application.services.SessionIssuer;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;

import java.util.Optional;

public class Login {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionIssuer sessionIssuer;
    private final String dummyHash;

    public Login(UserRepository userRepository, PasswordHasher passwordHasher, SessionIssuer sessionIssuer) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.sessionIssuer = sessionIssuer;
        this.dummyHash = passwordHasher.hash("dummy-password-for-timing");
    }

    public AuthResult execute(LoginRequest request) {
        Optional<User> found = userRepository.findByEmail(request.email().trim().toLowerCase());
        String hash = found.map(User::getPasswordHash).orElse(dummyHash);
        boolean valid = passwordHasher.matches(request.password(), hash);

        if (found.isEmpty() || !valid) {
            throw new UnauthorizedException("Email o contraseña incorrectos");
        }
        return sessionIssuer.issue(found.get());
    }
}
```

### `features/auth/application/dto/response/AuthUserResponse.java`

```java
package com.pey.api.features.auth.application.dto.response;

import com.pey.api.features.users.domain.entities.User;

import java.time.LocalDateTime;

public record AuthUserResponse(Long id, String name, String email, LocalDateTime createdAt) {
    public static AuthUserResponse from(User user) {
        return new AuthUserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}
```

## 5. Recursos del propio usuario con /me (users)

### `features/users/domain/entities/User.java`

```java
package com.pey.api.features.users.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class User {

    private Long id;
    private String name;
    private String email;
    private String passwordHash;
    private LocalDateTime createdAt;

    public void updateProfile(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
```

### `features/users/application/usecases/UpdateUser.java`

```java
package com.pey.api.features.users.application.usecases;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.core.exception.NotFoundException;
import com.pey.api.features.users.application.dto.request.UpdateUserRequest;
import com.pey.api.features.users.application.dto.response.UserResponse;
import com.pey.api.features.users.domain.entities.User;
import com.pey.api.features.users.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateUser {

    private final UserRepository userRepository;

    public UserResponse execute(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        String email = request.email().trim().toLowerCase();
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new BusinessException("Ya existe un usuario con ese email");
        }

        user.updateProfile(request.name().trim(), email);
        return UserResponse.from(userRepository.save(user));
    }
}
```

### `features/users/application/dto/request/UpdateUserRequest.java`

```java
package com.pey.api.features.users.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String name,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es válido")
        String email
) {
}
```

### `features/users/infrastructure/controllers/UserController.java`

```java
package com.pey.api.features.users.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.users.application.dto.request.UpdateUserRequest;
import com.pey.api.features.users.application.usecases.DeleteUser;
import com.pey.api.features.users.application.usecases.UpdateUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class UserController {

    private final UpdateUser updateUser;
    private final DeleteUser deleteUser;
    private final RequestReader reader;

    public ServerResponse updateMe(ServerRequest request) throws Exception {
        UpdateUserRequest body = reader.body(request, UpdateUserRequest.class);
        return ServerResponse.ok().body(updateUser.execute(reader.userId(request), body));
    }

    public ServerResponse deleteMe(ServerRequest request) {
        deleteUser.execute(reader.userId(request));
        return ServerResponse.noContent().build();
    }
}
```

### `features/users/infrastructure/routes/UserRoutes.java`

```java
package com.pey.api.features.users.infrastructure.routes;

import com.pey.api.features.users.infrastructure.controllers.UserController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class UserRoutes {

    @Bean
    public RouterFunction<ServerResponse> userRouter(UserController controller) {
        return route()
                .path("/api/users", r -> r
                        .PUT("/me", controller::updateMe)
                        .DELETE("/me", controller::deleteMe))
                .build();
    }
}
```

