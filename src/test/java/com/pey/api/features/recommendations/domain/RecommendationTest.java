package com.pey.api.features.recommendations.domain;

import com.pey.api.features.recommendations.domain.entities.Candidate;
import com.pey.api.features.recommendations.domain.entities.ModelChoice;
import com.pey.api.features.recommendations.domain.entities.Recommendation;
import com.pey.api.features.recommendations.domain.entities.RecommendationSource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.pey.api.features.recommendations.domain.CandidateFixtures.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendationTest {

    private final List<Candidate> candidates = List.of(candidate(1, "Papas", 0, 0), candidate(2, "Café", 0, 0));

    @Test
    void aceptaUnCarrilDeLaLista() {
        var recommendation = Recommendation.fromModel(new ModelChoice(2, "Un café para despertar"), candidates, "sueño");
        assertTrue(recommendation.isPresent());
        assertEquals("Café", recommendation.get().getCandidate().getProductName());
        assertEquals(RecommendationSource.AI, recommendation.get().getSource());
    }

    @Test
    void rechazaUnCarrilQueNoEstaEnLaLista() {
        assertTrue(Recommendation.fromModel(new ModelChoice(9, "Producto inventado"), candidates, null).isEmpty());
    }

    @Test
    void rechazaUnMensajeVacio() {
        assertTrue(Recommendation.fromModel(new ModelChoice(1, " "), candidates, null).isEmpty());
    }

    @Test
    void recortaMensajesLargos() {
        var recommendation = Recommendation.fromModel(new ModelChoice(1, "a".repeat(500)), candidates, null);
        assertEquals(Recommendation.MESSAGE_MAX_LENGTH, recommendation.orElseThrow().getMessage().length());
    }

    @Test
    void porVentasUsaElMensajeDelCandidato() {
        var recommendation = Recommendation.fromSales(candidate(1, "Papas", 2, 5), null);
        assertEquals(RecommendationSource.SALES, recommendation.getSource());
        assertEquals("Te recomendamos Papas: es lo más vendido a esta hora.", recommendation.getMessage());
    }
}
