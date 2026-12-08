package com.pey.api.features.products.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.products.application.dto.request.CreateProductRequest;
import com.pey.api.features.products.application.dto.request.UpdateProductRequest;
import com.pey.api.features.products.application.usecases.ActivateProduct;
import com.pey.api.features.products.application.usecases.CreateProduct;
import com.pey.api.features.products.application.usecases.DeactivateProduct;
import com.pey.api.features.products.application.usecases.DeleteProduct;
import com.pey.api.features.products.application.usecases.GetMyProducts;
import com.pey.api.features.products.application.usecases.GetProduct;
import com.pey.api.features.products.application.usecases.UpdateProduct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class ProductController {

    private final CreateProduct createProduct;
    private final GetMyProducts getMyProducts;
    private final GetProduct getProduct;
    private final UpdateProduct updateProduct;
    private final ActivateProduct activateProduct;
    private final DeactivateProduct deactivateProduct;
    private final DeleteProduct deleteProduct;
    private final RequestReader reader;

    public ServerResponse create(ServerRequest request) throws Exception {
        CreateProductRequest body = reader.body(request, CreateProductRequest.class);
        return ServerResponse.status(HttpStatus.CREATED).body(createProduct.execute(reader.userId(request), body));
    }

    public ServerResponse getMine(ServerRequest request) {
        return ServerResponse.ok().body(getMyProducts.execute(reader.userId(request)));
    }

    public ServerResponse getById(ServerRequest request) {
        return ServerResponse.ok().body(getProduct.execute(reader.userId(request), reader.pathId(request, "id")));
    }

    public ServerResponse update(ServerRequest request) throws Exception {
        UpdateProductRequest body = reader.body(request, UpdateProductRequest.class);
        return ServerResponse.ok()
                .body(updateProduct.execute(reader.userId(request), reader.pathId(request, "id"), body));
    }

    public ServerResponse activate(ServerRequest request) {
        return ServerResponse.ok().body(activateProduct.execute(reader.userId(request), reader.pathId(request, "id")));
    }

    public ServerResponse deactivate(ServerRequest request) {
        return ServerResponse.ok()
                .body(deactivateProduct.execute(reader.userId(request), reader.pathId(request, "id")));
    }

    public ServerResponse delete(ServerRequest request) {
        deleteProduct.execute(reader.userId(request), reader.pathId(request, "id"));
        return ServerResponse.noContent().build();
    }
}
