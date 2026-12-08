package com.pey.api.features.lanes.application.services;

import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import com.pey.api.features.lanes.application.dto.response.LaneResponse;
import com.pey.api.features.lanes.domain.entities.Lane;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class LaneResponder {

    private final ProductRepository productRepository;

    public LaneResponse one(Lane lane) {
        String productName = lane.hasProduct()
                ? productRepository.findById(lane.getProductId()).map(Product::getName).orElse(null)
                : null;
        return LaneResponse.from(lane, productName);
    }

    public List<LaneResponse> all(List<Lane> lanes) {
        return lanes.stream().map(this::one).toList();
    }
}
