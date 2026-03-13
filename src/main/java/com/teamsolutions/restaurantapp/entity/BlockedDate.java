package com.teamsolutions.restaurantapp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.Where;

import java.time.LocalDate;

@Entity
@Table(name = "blocked_date",
       uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "blocked_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE blocked_date SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class BlockedDate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(name = "blocked_date", nullable = false)
    private LocalDate blockedDate;

    private String reason;
}
