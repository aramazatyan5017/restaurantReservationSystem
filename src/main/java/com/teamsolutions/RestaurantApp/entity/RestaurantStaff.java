package com.teamsolutions.RestaurantApp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "restaurant_staff",
       uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "user_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantStaff extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
