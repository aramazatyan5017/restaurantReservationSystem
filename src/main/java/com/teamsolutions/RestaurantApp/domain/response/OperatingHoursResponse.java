package com.teamsolutions.RestaurantApp.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

public record OperatingHoursResponse(
        Long id,
        String dayOfWeek,
        LocalTime openTime,
        LocalTime closeTime,
        boolean closed) {
}
