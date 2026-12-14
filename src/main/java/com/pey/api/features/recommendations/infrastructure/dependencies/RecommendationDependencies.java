package com.pey.api.features.recommendations.infrastructure.dependencies;

import com.pey.api.features.machines.domain.repositories.MachineRepository;
import com.pey.api.features.recommendations.infrastructure.controllers.RecommendationController;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.recommendations.application.usecases.RecommendProduct;
import com.pey.api.features.recommendations.domain.gateways.RecommendationModel;
import com.pey.api.features.recommendations.domain.repositories.CandidateRepository;
import com.pey.api.features.recommendations.domain.repositories.RecommendationRepository;
import com.pey.api.features.recommendations.domain.services.BestSellerPicker;
import com.pey.api.features.recommendations.infrastructure.adapters.GroqPrompt;
import com.pey.api.features.recommendations.infrastructure.adapters.GroqRecommendationModel;
import com.pey.api.features.recommendations.infrastructure.adapters.MySQLCandidateRepository;
import com.pey.api.features.recommendations.infrastructure.adapters.MySQLRecommendationRepository;
import com.pey.api.features.recommendations.infrastructure.controllers.RecommendationDeviceController;
import com.pey.api.features.recommendations.infrastructure.properties.GroqProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

@Configuration
@EnableConfigurationProperties(GroqProperties.class)
public class RecommendationDependencies {

    @Bean
    public RecommendationModel recommendationModel(GroqProperties properties, ObjectMapper objectMapper) {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(8));
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
        return new GroqRecommendationModel(restClient, properties, new GroqPrompt(objectMapper), objectMapper);
    }

    @Bean
    public CandidateRepository candidateRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLCandidateRepository(jdbcTemplate);
    }

    @Bean
    public RecommendationRepository recommendationRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLRecommendationRepository(jdbcTemplate);
    }

    @Bean
    public BestSellerPicker bestSellerPicker() {
        return new BestSellerPicker();
    }

    @Bean
    public RecommendProduct recommendProduct(
            MachineAuthenticator machineAuthenticator,
            MachineRepository machineRepository,
            CandidateRepository candidateRepository,
            RecommendationModel recommendationModel,
            RecommendationRepository recommendationRepository,
            BestSellerPicker bestSellerPicker,
            Clock clock
    ) {
        return new RecommendProduct(machineAuthenticator, machineRepository, candidateRepository, recommendationModel,
                recommendationRepository, bestSellerPicker, clock);
    }

    @Bean
    public RecommendationDeviceController recommendationDeviceController(RecommendProduct recommendProduct,
                                                                         RequestReader reader) {
        return new RecommendationDeviceController(recommendProduct, reader);
    }

    @Bean
    public RecommendationController recommendationController(RecommendProduct recommendProduct,
                                                             RequestReader reader) {
        return new RecommendationController(recommendProduct, reader);
    }
}
