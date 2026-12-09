package com.pey.api.features.refunds.domain.entities;

public enum PaymentOutcome {

    APPLIED {
        @Override
        public boolean canBeRefunded(String saleStatus) {
            return DELIVERY_FAILED.equals(saleStatus);
        }
    },

    LATE {
        @Override
        public boolean canBeRefunded(String saleStatus) {
            return true;
        }
    },

    DUPLICATE {
        @Override
        public boolean canBeRefunded(String saleStatus) {
            return true;
        }
    },

    AMOUNT_MISMATCH {
        @Override
        public boolean canBeRefunded(String saleStatus) {
            return true;
        }
    };

    private static final String DELIVERY_FAILED = "DELIVERY_FAILED";

    public abstract boolean canBeRefunded(String saleStatus);
}
