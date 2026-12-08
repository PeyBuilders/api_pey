package com.pey.api.features.products.infrastructure.adapters;

import com.pey.api.features.products.domain.entities.Product;

public final class ProductMapper {

    private ProductMapper() {
    }

    public static ProductJpaEntity toEntity(Product product) {
        ProductJpaEntity entity = new ProductJpaEntity();
        entity.setId(product.getId());
        entity.setUserId(product.getUserId());
        entity.setName(product.getName());
        entity.setDescription(product.getDescription());
        entity.setImageUrl(product.getImageUrl());
        entity.setActive(product.isActive());
        entity.setCreatedAt(product.getCreatedAt());
        return entity;
    }

    public static Product toDomain(ProductJpaEntity entity) {
        return Product.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .name(entity.getName())
                .description(entity.getDescription())
                .imageUrl(entity.getImageUrl())
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
