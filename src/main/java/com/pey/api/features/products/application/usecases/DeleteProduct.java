package com.pey.api.features.products.application.usecases;

import com.pey.api.features.products.application.services.OwnedProductFinder;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteProduct {

    private final OwnedProductFinder finder;
    private final ProductRepository productRepository;

    public void execute(Long userId, Long productId) {
        productRepository.deleteById(finder.find(userId, productId).getId());
    }
}
