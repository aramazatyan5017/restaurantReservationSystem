package com.teamsolutions.RestaurantApp.repository;

import com.teamsolutions.RestaurantApp.entity.RestaurantTranslation;
import com.teamsolutions.RestaurantApp.entity.enums.Language;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestaurantTranslationRepository extends JpaRepository<RestaurantTranslation, Long> {

    List<RestaurantTranslation> findByRestaurantId(Long restaurantId);

    Optional<RestaurantTranslation> findByRestaurantIdAndLanguage(Long restaurantId, Language language);
}
