package com.pey.api.features.products.domain.repositories;

import com.pey.api.features.products.domain.entities.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    Product save(Product product);

    Optional<Product> findById(Long id);

    List<Product> findByUserId(Long userId);

    boolean existsByUserIdAndName(Long userId, String name);

    void deleteById(Long id);
}
