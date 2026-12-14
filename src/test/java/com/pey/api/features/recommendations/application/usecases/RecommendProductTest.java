package com.pey.api.features.recommendations.application.usecases;

import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.recommendations.application.dto.request.RecommendProductRequest;
import com.pey.api.features.recommendations.application.dto.response.RecommendationResponse;
import com.pey.api.features.recommendations.domain.entities.Candidate;
import com.pey.api.features.recommendations.domain.entities.ModelChoice;
import com.pey.api.features.recommendations.domain.entities.Recommendation;
import com.pey.api.features.recommendations.domain.exceptions.NoProductsAvailableException;
import com.pey.api.features.recommendations.domain.gateways.RecommendationModel;
import com.pey.api.features.recommendations.domain.services.BestSellerPicker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.pey.api.features.recommendations.domain.CandidateFixtures.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RecommendProductTest {

    private static final String KEY = "mk_test";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-11T20:00:00Z"), ZoneId.of("America/Mexico_City"));

    private final MachineAuthenticator authenticator = mock(MachineAuthenticator.class);
    private final MachineRepository machines = mock(MachineRepository.class);
    private final List<Recommendation> saved = new ArrayList<>();
    private List<Candidate> candidates;
    private int askedHour;

    @BeforeEach
    void setUp() {
        Machine machine = mock(Machine.class);
        when(machine.getId()).thenReturn(1L);
        when(authenticator.authenticate(KEY)).thenReturn(machine);
        candidates = List.of(candidate(1, "Papas", 0, 10), candidate(2, "Café", 4, 6));
    }

    @Test
    void usaLaRespuestaDeLaIaYLaGuarda() {
        RecommendationResponse response = useCase((list, hour, question) -> Optional.of(new ModelChoice(1, "Unas papas")))
                .execute(KEY, new RecommendProductRequest("  algo salado  "));

        assertEquals(1, response.laneNumber());
        assertEquals("AI", response.source());
        assertEquals(1, saved.size());
        assertEquals("algo salado", saved.getFirst().getQuestion());
        assertEquals(14, askedHour);
    }

    @Test
    void siLaIaFallaRecomiendaPorVentasSinGuardar() {
        RecommendationResponse response = useCase((list, hour, question) -> Optional.empty())
                .execute(KEY, null);

        assertEquals(2, response.laneNumber());
        assertEquals("SALES", response.source());
        assertTrue(saved.isEmpty());
    }

    @Test
    void siLaIaEligeUnCarrilQueNoExisteRecomiendaPorVentas() {
        RecommendationResponse response = useCase((list, hour, question) -> Optional.of(new ModelChoice(7, "Inventado")))
                .execute(KEY, new RecommendProductRequest(" "));

        assertEquals("SALES", response.source());
        assertTrue(saved.isEmpty());
    }

    @Test
    void sinProductosDisponiblesLanzaExcepcion() {
        candidates = List.of();
        RecommendProduct useCase = useCase((list, hour, question) -> Optional.empty());
        assertThrows(NoProductsAvailableException.class, () -> useCase.execute(KEY, null));
    }

    @Test
    void preguntaVaciaSeGuardaComoNula() {
        useCase((list, hour, question) -> Optional.of(new ModelChoice(2, "Un café"))).execute(KEY, new RecommendProductRequest(""));
        assertNull(saved.getFirst().getQuestion());
    }

    @Test
    void elDuenoPideLaRecomendacionDeSuMaquina() {
        Machine machine = Machine.builder().id(1L).userId(9L).name("M").active(true).build();
        when(machines.findById(1L)).thenReturn(Optional.of(machine));
        RecommendProduct useCase = useCase((list, hour, question) -> Optional.empty());

        assertEquals(2, useCase.execute(9L, 1L, null).laneNumber());
        assertThrows(MachineNotFoundException.class, () -> useCase.execute(8L, 1L, null));
    }

    private RecommendProduct useCase(RecommendationModel model) {
        return new RecommendProduct(
                authenticator,
                machines,
                (machineId, hour, since) -> {
                    askedHour = hour;
                    return candidates;
                },
                model,
                saved::add,
                new BestSellerPicker(),
                CLOCK
        );
    }
}
