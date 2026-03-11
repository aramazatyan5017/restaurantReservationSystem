package com.teamsolutions.RestaurantApp.repository;

import com.teamsolutions.RestaurantApp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * @author aram.azatyan | 3/9/2026 4:02 PM
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailAndDeletedFalse(String email);

    boolean existsByEmail(String email);

    Optional<User> findByPasswordResetToken(String passwordResetToken);
}
