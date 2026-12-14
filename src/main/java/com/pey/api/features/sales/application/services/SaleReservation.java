package com.pey.api.features.sales.application.services;

import com.pey.api.features.sales.domain.entities.CodiCharge;
import com.pey.api.features.sales.domain.entities.Sale;

public record SaleReservation(Sale sale, String productName, CodiCharge shownCharge) {
}
