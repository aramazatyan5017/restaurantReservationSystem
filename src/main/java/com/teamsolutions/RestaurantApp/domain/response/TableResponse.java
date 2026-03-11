package com.teamsolutions.RestaurantApp.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public record TableResponse(
        Long id,
        String tableNumber,
        int minCapacity,
        int maxCapacity,
        String zone,
        boolean active) {
}
