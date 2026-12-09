package com.pey.api.features.refunds.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.refunds.application.dto.request.RegisterRefundRequest;
import com.pey.api.features.refunds.application.usecases.GetMyRefunds;
import com.pey.api.features.refunds.application.usecases.RegisterRefund;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class RefundController {

    private final GetMyRefunds getMyRefunds;
    private final RegisterRefund registerRefund;
    private final RequestReader reader;

    public ServerResponse getMine(ServerRequest request) {
        String status = request.param("status").orElse(null);
        return ServerResponse.ok().body(getMyRefunds.execute(reader.userId(request), status));
    }

    public ServerResponse register(ServerRequest request) throws Exception {
        RegisterRefundRequest body = reader.body(request, RegisterRefundRequest.class);
        Long paymentId = reader.pathId(request, "paymentId");
        return ServerResponse.ok().body(registerRefund.execute(reader.userId(request), paymentId, body));
    }
}
