package com.teamsolutions.restaurantapp.service;

import com.teamsolutions.restaurantapp.domain.request.RegisterRequest;
import com.teamsolutions.restaurantapp.domain.response.AuthResponse;
import com.teamsolutions.restaurantapp.entity.Restaurant;
import com.teamsolutions.restaurantapp.entity.User;
import com.teamsolutions.restaurantapp.entity.enums.Role;
import com.teamsolutions.restaurantapp.exception.BadRequestException;
import com.teamsolutions.restaurantapp.exception.ResourceNotFoundException;
import com.teamsolutions.restaurantapp.repository.RestaurantRepository;
import com.teamsolutions.restaurantapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author aram.azatyan | 3/12/2026 11:45 AM
 */
@Service
public class BaseRestaurantService {

    @Autowired
    protected RestaurantRepository restaurantRepository;

    protected Restaurant getOwnedRestaurant(Long restaurantId, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (!restaurant.getOwner().getId().equals(ownerId)) {
            throw new BadRequestException("You do not own this restaurant");
        }

        return restaurant;
    }
}
