package com.pey.api.features.refunds.infrastructure.dependencies;

import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.refunds.application.usecases.GetMyRefunds;
import com.pey.api.features.refunds.application.usecases.RegisterRefund;
import com.pey.api.features.refunds.domain.repositories.RefundRepository;
import com.pey.api.features.refunds.infrastructure.adapters.MySQLRefundRepository;
import com.pey.api.features.refunds.infrastructure.adapters.RefundJpaRepository;
import com.pey.api.features.refunds.infrastructure.controllers.RefundController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class RefundDependencies {

    @Bean
    public RefundRepository refundRepository(RefundJpaRepository jpaRepository) {
        return new MySQLRefundRepository(jpaRepository);
    }

    @Bean
    public GetMyRefunds getMyRefunds(RefundRepository refundRepository) {
        return new GetMyRefunds(refundRepository);
    }

    @Bean
    public RegisterRefund registerRefund(RefundRepository refundRepository, TransactionRunner transactionRunner,
                                         Clock clock) {
        return new RegisterRefund(refundRepository, transactionRunner, clock);
    }

    @Bean
    public RefundController refundController(GetMyRefunds getMyRefunds, RegisterRefund registerRefund,
                                             RequestReader reader) {
        return new RefundController(getMyRefunds, registerRefund, reader);
    }
}
