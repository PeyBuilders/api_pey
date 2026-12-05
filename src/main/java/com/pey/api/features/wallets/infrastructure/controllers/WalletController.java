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
