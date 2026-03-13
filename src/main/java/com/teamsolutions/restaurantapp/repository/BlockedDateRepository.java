package com.teamsolutions.restaurantapp.repository;

import com.teamsolutions.restaurantapp.entity.BlockedDate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BlockedDateRepository extends JpaRepository<BlockedDate, Long> {

    List<BlockedDate> findByRestaurantId(Long restaurantId);

    boolean existsByRestaurantIdAndBlockedDate(Long restaurantId, LocalDate date);
}
