package com.teamsolutions.RestaurantApp.entity;

import com.teamsolutions.RestaurantApp.entity.enums.Language;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "restaurant_translation",
       uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "language"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantTranslation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Language language;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;
}
