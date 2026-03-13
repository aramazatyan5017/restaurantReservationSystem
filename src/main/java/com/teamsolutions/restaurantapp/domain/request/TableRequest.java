package com.teamsolutions.restaurantapp.domain.request;

import com.teamsolutions.restaurantapp.entity.enums.TableZone;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TableRequest(
        @NotBlank String tableNumber,
        @Min(1) int minCapacity,
        @Min(1) int maxCapacity,
        @NotNull TableZone zone) {
}
