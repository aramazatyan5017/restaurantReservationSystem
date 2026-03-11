package com.teamsolutions.RestaurantApp.domain.response;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @author aram.azatyan | 3/9/2026 6:37 PM
 */
public record ReservationResponse(
        Long id,
        String restaurantName,
        Long restaurantId,
        String tableNumber,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        int partySize,
        String status,
        String specialRequests,
        String customerName,
        String customerEmail) {
}
