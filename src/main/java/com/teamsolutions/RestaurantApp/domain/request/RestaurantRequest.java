package com.teamsolutions.RestaurantApp.domain.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record RestaurantRequest(
        @NotBlank String name,
        String description,
        @NotBlank String address,
        Double latitude,
        Double longitude,
        String cuisineType,
        @Min(1) @Max(4) Integer priceRange,
        String phoneNumber,
        @Valid List<TranslationRequest> translations) {

        public record TranslationRequest(
                @NotBlank String language,
                @NotBlank String name,
                String description) {
        }
}
