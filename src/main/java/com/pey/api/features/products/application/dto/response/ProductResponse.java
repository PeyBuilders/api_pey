package com.pey.api.features.products.application.dto.response;

import com.pey.api.features.products.domain.entities.Product;

import java.time.LocalDateTime;

public record ProductResponse(Long id, String name, String description, String imageUrl, boolean active,
                              LocalDateTime createdAt) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getImageUrl(), product.isActive(), product.getCreatedAt());
    }
}
