package com.pey.api.features.products.application.usecases;

import com.pey.api.features.products.application.dto.response.ProductResponse;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetMyProducts {

    private final ProductRepository productRepository;

    public List<ProductResponse> execute(Long userId) {
        return productRepository.findByUserId(userId).stream().map(ProductResponse::from).toList();
    }
}
