package com.pey.api.features.transactions.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.transactions.application.dto.request.CreateTransactionRequest;
import com.pey.api.features.transactions.application.usecases.CreateTransaction;
import com.pey.api.features.transactions.application.usecases.GetTransactionById;
import com.pey.api.features.transactions.application.usecases.GetTransactionsByWallet;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class TransactionController {

    private final CreateTransaction createTransaction;
    private final GetTransactionById getTransactionById;
    private final GetTransactionsByWallet getTransactionsByWallet;
    private final RequestReader reader;

    public ServerResponse create(ServerRequest request) throws Exception {
        CreateTransactionRequest body = reader.body(request, CreateTransactionRequest.class);
        return ServerResponse.status(HttpStatus.CREATED).body(createTransaction.execute(reader.userId(request), body));
    }

    public ServerResponse getById(ServerRequest request) {
        return ServerResponse.ok().body(getTransactionById.execute(reader.userId(request), reader.pathId(request, "id")));
    }

    public ServerResponse getByWallet(ServerRequest request) {
        return ServerResponse.ok().body(getTransactionsByWallet.execute(reader.userId(request), reader.pathId(request, "walletId")));
    }
}
