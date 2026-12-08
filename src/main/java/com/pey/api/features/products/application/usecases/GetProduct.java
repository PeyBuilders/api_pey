package com.pey.api.features.products.application.usecases;

import com.pey.api.features.products.application.dto.response.ProductResponse;
import com.pey.api.features.products.application.services.OwnedProductFinder;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetProduct {

    private final OwnedProductFinder finder;

    public ProductResponse execute(Long userId, Long productId) {
        return ProductResponse.from(finder.find(userId, productId));
    }
}
