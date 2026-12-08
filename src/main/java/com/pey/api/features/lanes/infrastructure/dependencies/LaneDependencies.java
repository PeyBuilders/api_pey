package com.pey.api.features.lanes.infrastructure.dependencies;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import com.pey.api.features.lanes.application.services.LaneResponder;
import com.pey.api.features.lanes.application.services.OwnedLaneFinder;
import com.pey.api.features.lanes.application.usecases.AssignLaneProduct;
import com.pey.api.features.lanes.application.usecases.ClearLaneProduct;
import com.pey.api.features.lanes.application.usecases.CreateLane;
import com.pey.api.features.lanes.application.usecases.DeleteLane;
import com.pey.api.features.lanes.application.usecases.DisableLane;
import com.pey.api.features.lanes.application.usecases.EnableLane;
import com.pey.api.features.lanes.application.usecases.GetMachineLanes;
import com.pey.api.features.lanes.application.usecases.UpdateLane;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import com.pey.api.features.lanes.infrastructure.adapters.LaneJpaRepository;
import com.pey.api.features.lanes.infrastructure.adapters.MySQLLaneRepository;
import com.pey.api.features.lanes.infrastructure.controllers.LaneController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LaneDependencies {

    @Bean
    public LaneRepository laneRepository(LaneJpaRepository jpaRepository) {
        return new MySQLLaneRepository(jpaRepository);
    }

    @Bean
    public OwnedLaneFinder ownedLaneFinder(MachineRepository machineRepository, LaneRepository laneRepository) {
        return new OwnedLaneFinder(machineRepository, laneRepository);
    }

    @Bean
    public LaneResponder laneResponder(ProductRepository productRepository) {
        return new LaneResponder(productRepository);
    }

    @Bean
    public CreateLane createLane(OwnedLaneFinder finder, LaneRepository laneRepository, LaneResponder responder) {
        return new CreateLane(finder, laneRepository, responder);
    }

    @Bean
    public GetMachineLanes getMachineLanes(OwnedLaneFinder finder, LaneRepository laneRepository,
                                           LaneResponder responder) {
        return new GetMachineLanes(finder, laneRepository, responder);
    }

    @Bean
    public UpdateLane updateLane(OwnedLaneFinder finder, LaneRepository laneRepository, LaneResponder responder) {
        return new UpdateLane(finder, laneRepository, responder);
    }

    @Bean
    public AssignLaneProduct assignLaneProduct(OwnedLaneFinder finder, LaneRepository laneRepository,
                                               ProductRepository productRepository, LaneResponder responder) {
        return new AssignLaneProduct(finder, laneRepository, productRepository, responder);
    }

    @Bean
    public ClearLaneProduct clearLaneProduct(OwnedLaneFinder finder, LaneRepository laneRepository,
                                             LaneResponder responder) {
        return new ClearLaneProduct(finder, laneRepository, responder);
    }

    @Bean
    public EnableLane enableLane(OwnedLaneFinder finder, LaneRepository laneRepository, LaneResponder responder) {
        return new EnableLane(finder, laneRepository, responder);
    }

    @Bean
    public DisableLane disableLane(OwnedLaneFinder finder, LaneRepository laneRepository, LaneResponder responder) {
        return new DisableLane(finder, laneRepository, responder);
    }

    @Bean
    public DeleteLane deleteLane(OwnedLaneFinder finder, LaneRepository laneRepository) {
        return new DeleteLane(finder, laneRepository);
    }

    @Bean
    public LaneController laneController(CreateLane createLane, GetMachineLanes getMachineLanes,
                                         UpdateLane updateLane, AssignLaneProduct assignLaneProduct,
                                         ClearLaneProduct clearLaneProduct, EnableLane enableLane,
                                         DisableLane disableLane, DeleteLane deleteLane, RequestReader reader) {
        return new LaneController(createLane, getMachineLanes, updateLane, assignLaneProduct, clearLaneProduct,
                enableLane, disableLane, deleteLane, reader);
    }
}
