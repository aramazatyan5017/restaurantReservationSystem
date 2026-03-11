package com.teamsolutions.RestaurantApp.repository;

import com.teamsolutions.RestaurantApp.entity.RestaurantStaff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestaurantStaffRepository extends JpaRepository<RestaurantStaff, Long> {

    List<RestaurantStaff> findByRestaurantIdAndDeletedFalse(Long restaurantId);

    Optional<RestaurantStaff> findByRestaurantIdAndUserId(Long restaurantId, Long userId);

    boolean existsByRestaurantIdAndUserId(Long restaurantId, Long userId);

    List<RestaurantStaff> findByUserIdAndDeletedFalse(Long userId);
}
