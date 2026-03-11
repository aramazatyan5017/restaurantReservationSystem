package com.teamsolutions.RestaurantApp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "reservation_rule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationRule extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false, unique = true)
    private Restaurant restaurant;

    @Column(name = "slot_duration_minutes", nullable = false)
    @Builder.Default
    private int slotDurationMinutes = 60;

    @Column(name = "buffer_minutes", nullable = false)
    @Builder.Default
    private int bufferMinutes = 15;

    @Column(name = "max_advance_days", nullable = false)
    @Builder.Default
    private int maxAdvanceDays = 30;

    @Column(name = "cancellation_window_hours", nullable = false)
    @Builder.Default
    private int cancellationWindowHours = 2;
}
