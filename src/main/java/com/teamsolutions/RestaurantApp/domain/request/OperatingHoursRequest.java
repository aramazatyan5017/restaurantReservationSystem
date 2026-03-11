package com.teamsolutions.RestaurantApp.domain.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

public record OperatingHoursRequest(
        @NotNull String dayOfWeek,
        @NotNull LocalTime openTime,
        @NotNull LocalTime closeTime,
        boolean closed) {
}
