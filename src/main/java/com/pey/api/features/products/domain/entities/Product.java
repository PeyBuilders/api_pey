package com.pey.api.features.products.domain.entities;

import com.pey.api.features.products.domain.exceptions.ProductNotFoundException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Product {

    private Long id;
    private Long userId;
    private String name;
    private String description;
    private String imageUrl;
    private boolean active;
    private LocalDateTime createdAt;

    public static Product create(Long userId, String name, String description, String imageUrl) {
        return Product.builder()
                .userId(userId)
                .name(name.trim())
                .description(blankToNull(description))
                .imageUrl(blankToNull(imageUrl))
                .active(true)
                .build();
    }

    public boolean isOwnedBy(Long ownerId) {
        return userId.equals(ownerId);
    }

    public void ensureOwnedBy(Long ownerId) {
        if (!isOwnedBy(ownerId)) {
            throw new ProductNotFoundException();
        }
    }

    public void update(String name, String description, String imageUrl) {
        this.name = name.trim();
        this.description = blankToNull(description);
        this.imageUrl = blankToNull(imageUrl);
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
