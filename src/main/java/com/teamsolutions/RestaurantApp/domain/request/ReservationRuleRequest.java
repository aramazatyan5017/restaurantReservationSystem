package com.teamsolutions.RestaurantApp.domain.request;

import jakarta.validation.constraints.Min;
import lombok.Data;

public record ReservationRuleRequest(
        @Min(15) int slotDurationMinutes,
        @Min(0) int bufferMinutes,
        @Min(1) int maxAdvanceDays,
        @Min(0) int cancellationWindowHours) {
}
