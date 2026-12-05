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
