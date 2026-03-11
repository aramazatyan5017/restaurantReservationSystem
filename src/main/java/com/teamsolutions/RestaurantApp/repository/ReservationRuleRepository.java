package com.teamsolutions.RestaurantApp.repository;

import com.teamsolutions.RestaurantApp.entity.ReservationRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservationRuleRepository extends JpaRepository<ReservationRule, Long> {

    Optional<ReservationRule> findByRestaurantId(Long restaurantId);
}
