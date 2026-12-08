package com.pey.api.features.products.infrastructure.adapters;

import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.exceptions.ProductInUseException;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLProductRepository implements ProductRepository {

    private final ProductJpaRepository jpaRepository;

    @Override
    public Product save(Product product) {
        return ProductMapper.toDomain(jpaRepository.save(ProductMapper.toEntity(product)));
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jpaRepository.findById(id).map(ProductMapper::toDomain);
    }

    @Override
    public List<Product> findByUserId(Long userId) {
        return jpaRepository.findByUserIdOrderByNameAsc(userId).stream().map(ProductMapper::toDomain).toList();
    }

    @Override
    public boolean existsByUserIdAndName(Long userId, String name) {
        return jpaRepository.existsByUserIdAndName(userId, name);
    }

    @Override
    public void deleteById(Long id) {
        try {
            jpaRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ProductInUseException();
        }
    }
}
