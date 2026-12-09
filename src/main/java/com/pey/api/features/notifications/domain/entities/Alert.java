package com.pey.api.features.notifications.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Alert {

    private AlertType type;
    private Long userId;
    private String text;

    public static Alert forLane(LaneSnapshot lane) {
        AlertType type = lane.getLevel().alertType();
        String text = type.title() + ": " + lane.getMachineName() + ", carril " + lane.getLaneNumber()
                + " (" + lane.getProductName() + "). Quedan " + lane.getStock() + ".";
        return new Alert(type, lane.getOwnerId(), text);
    }

    public static Alert forRefund(PendingRefund refund) {
        AlertType type = AlertType.REFUND_PENDING;
        String text = type.title() + ": pago #" + refund.getPaymentId() + " (" + refund.getOutcome() + ") por $"
                + refund.getAmount() + " en " + refund.getMachineName() + ", carril " + refund.getLaneNumber()
                + ". Devuélvelo por SPEI y regístralo en el panel.";
        return new Alert(type, refund.getOwnerId(), text);
    }

    public static Alert test(Long userId) {
        return new Alert(AlertType.REFUND_PENDING, userId, "Prueba de avisos de la máquina expendedora: todo listo.");
    }
}
