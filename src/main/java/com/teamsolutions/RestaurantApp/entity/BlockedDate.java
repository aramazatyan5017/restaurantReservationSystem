package com.teamsolutions.RestaurantApp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "blocked_date",
       uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "blocked_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlockedDate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(name = "blocked_date", nullable = false)
    private LocalDate blockedDate;

    private String reason;
}
