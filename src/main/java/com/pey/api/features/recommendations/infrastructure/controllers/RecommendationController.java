package com.pey.api.features.recommendations.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.recommendations.application.dto.request.RecommendProductRequest;
import com.pey.api.features.recommendations.application.usecases.RecommendProduct;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendProduct recommendProduct;
    private final RequestReader reader;

    public ServerResponse recommend(ServerRequest request) throws Exception {
        RecommendProductRequest body = reader.optionalBody(request, RecommendProductRequest.class);
        return ServerResponse.ok().body(recommendProduct.execute(
                reader.userId(request), reader.pathId(request, "machineId"), body));
    }
}
