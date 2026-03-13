package com.teamsolutions.restaurantapp.domain.response;

public record TableResponse(
        Long id,
        String tableNumber,
        int minCapacity,
        int maxCapacity,
        String zone,
        boolean active) {
}
