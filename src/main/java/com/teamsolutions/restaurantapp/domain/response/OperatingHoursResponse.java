package com.teamsolutions.restaurantapp.domain.response;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record OperatingHoursResponse(
        Long id,
        DayOfWeek dayOfWeek,
        LocalTime openTime,
        LocalTime closeTime,
        boolean closed) {
}
