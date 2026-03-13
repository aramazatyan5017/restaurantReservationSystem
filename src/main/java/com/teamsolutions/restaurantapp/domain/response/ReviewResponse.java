package com.teamsolutions.restaurantapp.domain.response;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        String customerName,
        int rating,
        String comment,
        String ownerResponse,
        LocalDateTime createdAt) {
}
