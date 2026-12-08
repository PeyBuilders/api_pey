package com.pey.api.features.lanes.application.usecases;

import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.exceptions.ProductNotFoundException;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import com.pey.api.features.lanes.application.dto.request.AssignLaneProductRequest;
import com.pey.api.features.lanes.application.dto.response.LaneResponse;
import com.pey.api.features.lanes.application.services.LaneResponder;
import com.pey.api.features.lanes.application.services.OwnedLaneFinder;
import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.exceptions.InvalidLaneConfigException;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AssignLaneProduct {

    private final OwnedLaneFinder finder;
    private final LaneRepository laneRepository;
    private final ProductRepository productRepository;
    private final LaneResponder responder;

    public LaneResponse execute(Long userId, Long machineId, Long laneId, AssignLaneProductRequest request) {
        Lane lane = finder.lane(userId, machineId, laneId);
        Product product = productRepository.findById(request.productId()).orElseThrow(ProductNotFoundException::new);
        product.ensureOwnedBy(userId);
        if (!product.isActive()) {
            throw new InvalidLaneConfigException("El producto está desactivado");
        }
        lane.assignProduct(product.getId(), request.price());
        return responder.one(laneRepository.save(lane));
    }
}
