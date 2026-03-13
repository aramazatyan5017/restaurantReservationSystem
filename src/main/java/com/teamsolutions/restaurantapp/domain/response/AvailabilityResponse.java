package com.teamsolutions.restaurantapp.domain.response;

import java.time.LocalTime;
import java.util.List;

/**
 * @author aram.azatyan | 3/9/2026 6:30 PM
 */
public record AvailabilityResponse(
        List<TimeSlot> availableSlots) {

        public record TimeSlot(
                LocalTime startTime,
                LocalTime endTime,
                int availableTables) {
        }
}
