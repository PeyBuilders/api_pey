package com.pey.api.features.products.application.usecases;

import com.pey.api.features.products.application.dto.response.ProductResponse;
import com.pey.api.features.products.application.services.OwnedProductFinder;
import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeactivateProduct {

    private final OwnedProductFinder finder;
    private final ProductRepository productRepository;

    public ProductResponse execute(Long userId, Long productId) {
        Product product = finder.find(userId, productId);
        product.deactivate();
        return ProductResponse.from(productRepository.save(product));
    }
}
