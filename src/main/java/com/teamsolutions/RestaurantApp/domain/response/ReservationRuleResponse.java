package com.teamsolutions.RestaurantApp.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public record ReservationRuleResponse(
        int slotDurationMinutes,
        int bufferMinutes,
        int maxAdvanceDays,
        int cancellationWindowHours) {
}
