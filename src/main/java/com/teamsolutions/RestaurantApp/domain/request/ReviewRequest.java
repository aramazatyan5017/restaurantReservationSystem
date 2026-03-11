package com.teamsolutions.RestaurantApp.domain.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public record ReviewRequest(
        @NotNull Long reservationId,
        @Min(1) @Max(5) int rating,
        String comment) {
}
