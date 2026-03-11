package com.teamsolutions.RestaurantApp.domain.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public record TableRequest(
        @NotBlank String tableNumber,
        @Min(1) int minCapacity,
        @Min(1) int maxCapacity,
        @NotNull String zone) {
}
