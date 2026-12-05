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
