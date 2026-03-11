package com.teamsolutions.RestaurantApp.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        String customerName,
        int rating,
        String comment,
        String ownerResponse,
        LocalDateTime createdAt) {
}
