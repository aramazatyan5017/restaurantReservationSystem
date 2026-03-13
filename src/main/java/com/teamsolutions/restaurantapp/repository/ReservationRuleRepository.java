package com.teamsolutions.restaurantapp.repository;

import com.teamsolutions.restaurantapp.entity.ReservationRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservationRuleRepository extends JpaRepository<ReservationRule, Long> {

    Optional<ReservationRule> findByRestaurantId(Long restaurantId);
}
