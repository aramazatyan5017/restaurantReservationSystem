package com.teamsolutions.restaurantapp.service;

import com.teamsolutions.restaurantapp.domain.request.RegisterRequest;
import com.teamsolutions.restaurantapp.domain.response.AuthResponse;
import com.teamsolutions.restaurantapp.domain.response.UserResponse;
import com.teamsolutions.restaurantapp.entity.Restaurant;
import com.teamsolutions.restaurantapp.entity.RestaurantStaff;
import com.teamsolutions.restaurantapp.entity.User;
import com.teamsolutions.restaurantapp.entity.enums.Role;
import com.teamsolutions.restaurantapp.exception.BadRequestException;
import com.teamsolutions.restaurantapp.repository.RestaurantStaffRepository;
import com.teamsolutions.restaurantapp.repository.UserRepository;
import com.teamsolutions.restaurantapp.security.jwt.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author aram.azatyan | 3/13/2026 12:54 PM
 */
@Service
public class StaffService extends BaseRestaurantService {

    @Autowired
    private RestaurantStaffRepository staffRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthResponse register(Long restaurantId, RegisterRequest request, Long ownerId) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email is already registered");
        }

        Restaurant restaurant = getOwnedRestaurant(restaurantId, ownerId);

        User user = User.builder()
                        .name(request.name())
                        .email(request.email())
                        .password(passwordEncoder.encode(request.password()))
                        .phoneNumber(request.phoneNumber())
                        .role(Role.RESTAURANT_STAFF)
                        .build();

        user = userRepository.save(user);

        RestaurantStaff staff = RestaurantStaff.builder()
                .restaurant(restaurant)
                .user(user)
                .build();

        staffRepository.save(staff);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        return new AuthResponse(token, mapToUserResponse(user));
    }

    public Page<UserResponse> getStaffMembers(Long restaurantId, Long ownerId, Pageable pageable) {
        getOwnedRestaurant(restaurantId, ownerId);

        return staffRepository.findByRestaurantId(restaurantId, pageable)
                              .map(s -> mapToUserResponse(s.getUser()));
    }

    public UserResponse getStaffMember(Long restaurantId, Long staffId, Long ownerId) {
        getOwnedRestaurant(restaurantId, ownerId);

        RestaurantStaff staff = staffRepository.findByRestaurantIdAndUserId(restaurantId, staffId)
                .orElseThrow(() -> new BadRequestException("Staff member not found"));

        return mapToUserResponse(staff.getUser());
    }

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole().name(),
                user.getPreferredLanguage().name()
        );
    }
}
