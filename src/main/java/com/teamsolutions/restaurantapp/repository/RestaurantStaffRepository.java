package com.teamsolutions.restaurantapp.repository;

import com.teamsolutions.restaurantapp.entity.RestaurantStaff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestaurantStaffRepository extends JpaRepository<RestaurantStaff, Long> {

    Page<RestaurantStaff> findByRestaurantId(Long restaurantId, Pageable pageable);

    Optional<RestaurantStaff> findByRestaurantIdAndUserId(Long restaurantId, Long userId);

    boolean existsByRestaurantIdAndUserId(Long restaurantId, Long userId);

    List<RestaurantStaff> findByUserId(Long userId);
}
