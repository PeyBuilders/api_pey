package com.pey.api.features.recommendations.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Candidate {

    private Long laneId;
    private int laneNumber;
    private Long productId;
    private String productName;
    private String description;
    private BigDecimal price;
    private int soldThisHour;
    private int soldTotal;

    public String salesPitch() {
        if (soldThisHour > 0) {
            return "Te recomendamos " + productName + ": es lo más vendido a esta hora.";
        }
        if (soldTotal > 0) {
            return "Te recomendamos " + productName + ": es de lo más vendido.";
        }
        return "Te recomendamos " + productName + ": está disponible ahora.";
    }
}
