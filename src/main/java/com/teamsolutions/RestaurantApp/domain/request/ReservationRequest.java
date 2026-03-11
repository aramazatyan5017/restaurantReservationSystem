package com.teamsolutions.RestaurantApp.domain.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationRequest(
        @NotNull Long restaurantId,
        @NotNull @Future LocalDate date,
        @NotNull LocalTime time,
        @Min(1) int partySize,
        String specialRequests) {
}
