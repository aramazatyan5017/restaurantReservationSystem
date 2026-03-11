package com.teamsolutions.RestaurantApp.entity;

import com.teamsolutions.RestaurantApp.entity.enums.TableZone;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "restaurant_table",
       uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "table_number"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantTable extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(name = "table_number", nullable = false)
    private String tableNumber;

    @Column(name = "min_capacity", nullable = false)
    private int minCapacity;

    @Column(name = "max_capacity", nullable = false)
    private int maxCapacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TableZone zone;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
