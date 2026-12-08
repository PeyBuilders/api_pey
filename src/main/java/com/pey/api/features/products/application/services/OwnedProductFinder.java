package com.pey.api.features.products.application.services;

import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.exceptions.ProductNotFoundException;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OwnedProductFinder {

    private final ProductRepository productRepository;

    public Product find(Long userId, Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(ProductNotFoundException::new);
        product.ensureOwnedBy(userId);
        return product;
    }
}
