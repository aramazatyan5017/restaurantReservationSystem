package com.teamsolutions.restaurantapp.domain.response;

public record ReservationRuleResponse(
        int slotDurationMinutes,
        int bufferMinutes,
        int maxAdvanceDays,
        int cancellationWindowHours) {
}
