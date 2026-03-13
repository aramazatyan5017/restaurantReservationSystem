package com.teamsolutions.restaurantapp.repository;

import com.teamsolutions.restaurantapp.entity.RestaurantTranslation;
import com.teamsolutions.restaurantapp.entity.enums.Language;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestaurantTranslationRepository extends JpaRepository<RestaurantTranslation, Long> {

    List<RestaurantTranslation> findByRestaurantId(Long restaurantId);

    Optional<RestaurantTranslation> findByRestaurantIdAndLanguage(Long restaurantId, Language language);
}
