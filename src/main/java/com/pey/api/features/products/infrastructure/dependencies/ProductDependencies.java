package com.pey.api.features.products.infrastructure.dependencies;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.products.application.services.OwnedProductFinder;
import com.pey.api.features.products.application.usecases.ActivateProduct;
import com.pey.api.features.products.application.usecases.CreateProduct;
import com.pey.api.features.products.application.usecases.DeactivateProduct;
import com.pey.api.features.products.application.usecases.DeleteProduct;
import com.pey.api.features.products.application.usecases.GetMyProducts;
import com.pey.api.features.products.application.usecases.GetProduct;
import com.pey.api.features.products.application.usecases.UpdateProduct;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import com.pey.api.features.products.infrastructure.adapters.MySQLProductRepository;
import com.pey.api.features.products.infrastructure.adapters.ProductJpaRepository;
import com.pey.api.features.products.infrastructure.controllers.ProductController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProductDependencies {

    @Bean
    public ProductRepository productRepository(ProductJpaRepository jpaRepository) {
        return new MySQLProductRepository(jpaRepository);
    }

    @Bean
    public OwnedProductFinder ownedProductFinder(ProductRepository productRepository) {
        return new OwnedProductFinder(productRepository);
    }

    @Bean
    public CreateProduct createProduct(ProductRepository productRepository) {
        return new CreateProduct(productRepository);
    }

    @Bean
    public GetMyProducts getMyProducts(ProductRepository productRepository) {
        return new GetMyProducts(productRepository);
    }

    @Bean
    public GetProduct getProduct(OwnedProductFinder finder) {
        return new GetProduct(finder);
    }

    @Bean
    public UpdateProduct updateProduct(OwnedProductFinder finder, ProductRepository productRepository) {
        return new UpdateProduct(finder, productRepository);
    }

    @Bean
    public ActivateProduct activateProduct(OwnedProductFinder finder, ProductRepository productRepository) {
        return new ActivateProduct(finder, productRepository);
    }

    @Bean
    public DeactivateProduct deactivateProduct(OwnedProductFinder finder, ProductRepository productRepository) {
        return new DeactivateProduct(finder, productRepository);
    }

    @Bean
    public DeleteProduct deleteProduct(OwnedProductFinder finder, ProductRepository productRepository) {
        return new DeleteProduct(finder, productRepository);
    }

    @Bean
    public ProductController productController(CreateProduct createProduct, GetMyProducts getMyProducts,
                                               GetProduct getProduct, UpdateProduct updateProduct,
                                               ActivateProduct activateProduct, DeactivateProduct deactivateProduct,
                                               DeleteProduct deleteProduct, RequestReader reader) {
        return new ProductController(createProduct, getMyProducts, getProduct, updateProduct, activateProduct,
                deactivateProduct, deleteProduct, reader);
    }
}
