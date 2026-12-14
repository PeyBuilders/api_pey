package com.pey.api.features.dashboard.domain.entities;

public enum MachineRole {
    OWNER {
        @Override
        public SaleDetail visible(SaleDetail sale) {
            return sale;
        }
    },
    VIEWER {
        @Override
        public SaleDetail visible(SaleDetail sale) {
            return sale.withoutPaymentReferences();
        }
    };

    public abstract SaleDetail visible(SaleDetail sale);
}
