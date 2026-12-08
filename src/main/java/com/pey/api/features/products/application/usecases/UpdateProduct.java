package com.pey.api.features.products.application.usecases;

import com.pey.api.features.products.application.dto.request.UpdateProductRequest;
import com.pey.api.features.products.application.dto.response.ProductResponse;
import com.pey.api.features.products.application.services.OwnedProductFinder;
import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.exceptions.ProductNameTakenException;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateProduct {

    private final OwnedProductFinder finder;
    private final ProductRepository productRepository;

    public ProductResponse execute(Long userId, Long productId, UpdateProductRequest request) {
        Product product = finder.find(userId, productId);
        String name = request.name().trim();
        if (!product.getName().equals(name) && productRepository.existsByUserIdAndName(userId, name)) {
            throw new ProductNameTakenException();
        }
        product.update(name, request.description(), request.imageUrl());
        return ProductResponse.from(productRepository.save(product));
    }
}
