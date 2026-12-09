package com.pey.api.features.machines.domain.entities;

import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Machine {

    private static final int COORDINATE_DECIMALS = 6;

    private Long id;
    private Long userId;
    private String name;
    private String locationName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String apiKeyHash;
    private boolean active;
    private LocalDateTime createdAt;

    public static Machine register(Long userId, String name, String locationName, String apiKeyHash) {
        return Machine.builder()
                .userId(userId)
                .name(name.trim())
                .locationName(blankToNull(locationName))
                .apiKeyHash(apiKeyHash)
                .active(true)
                .build();
    }

    public boolean isOwnedBy(Long ownerId) {
        return userId.equals(ownerId);
    }

    public void ensureOwnedBy(Long ownerId) {
        if (!isOwnedBy(ownerId)) {
            throw new MachineNotFoundException();
        }
    }

    public void rename(String name, String locationName) {
        this.name = name.trim();
        this.locationName = blankToNull(locationName);
    }

    public void locate(BigDecimal latitude, BigDecimal longitude) {
        if (latitude == null || longitude == null) {
            return;
        }
        this.latitude = latitude.setScale(COORDINATE_DECIMALS, RoundingMode.HALF_UP);
        this.longitude = longitude.setScale(COORDINATE_DECIMALS, RoundingMode.HALF_UP);
    }

    public void rotateKey(String apiKeyHash) {
        this.apiKeyHash = apiKeyHash;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
