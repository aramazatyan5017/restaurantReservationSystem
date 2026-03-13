package com.teamsolutions.restaurantapp.repository;

import com.teamsolutions.restaurantapp.entity.OperatingHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface OperatingHoursRepository extends JpaRepository<OperatingHours, Long> {

    List<OperatingHours> findByRestaurantId(Long restaurantId);

    Optional<OperatingHours> findByRestaurantIdAndDayOfWeek(Long restaurantId, DayOfWeek dayOfWeek);
}
