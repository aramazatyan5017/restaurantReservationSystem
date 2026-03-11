package com.teamsolutions.RestaurantApp.domain.response;

import java.util.List;

public record RestaurantResponse(
        Long id,
        String name,
        String description,
        String address,
        Double latitude,
        Double longitude,
        String cuisineType,
        Integer priceRange,
        String phoneNumber,
        String status,
        Double averageRating,
        Integer reviewCount,
        boolean manualApproval,
        List<OperatingHoursResponse> operatingHours,
        List<TableResponse> tables,
        ReservationRuleResponse reservationRule) {

}
