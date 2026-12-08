package com.pey.api.features.products.application.usecases;

import com.pey.api.features.products.application.dto.request.CreateProductRequest;
import com.pey.api.features.products.application.dto.response.ProductResponse;
import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.exceptions.ProductNameTakenException;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateProduct {

    private final ProductRepository productRepository;

    public ProductResponse execute(Long userId, CreateProductRequest request) {
        String name = request.name().trim();
        if (productRepository.existsByUserIdAndName(userId, name)) {
            throw new ProductNameTakenException();
        }
        return ProductResponse.from(productRepository.save(
                Product.create(userId, name, request.description(), request.imageUrl())));
    }
}
