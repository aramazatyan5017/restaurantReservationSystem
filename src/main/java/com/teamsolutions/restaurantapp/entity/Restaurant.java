package com.teamsolutions.restaurantapp.entity;

import com.teamsolutions.restaurantapp.entity.enums.RestaurantStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "restaurant")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE restaurant SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Restaurant extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String address;

    private Double latitude;

    private Double longitude;

    @Column(name = "cuisine_type")
    private String cuisineType;

    @Column(name = "price_range")
    private Integer priceRange;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RestaurantStatus status = RestaurantStatus.PENDING_APPROVAL;

    @Column(name = "manual_approval", nullable = false)
    @Builder.Default
    private boolean manualApproval = false;

    @Column(name = "no_show_threshold")
    @Builder.Default
    private Integer noShowThreshold = 3;

    @Column(name = "require_phone_verification", nullable = false)
    @Builder.Default
    private boolean requirePhoneVerification = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
//    @SQLRestriction("deleted = false")
//    @BatchSize(size = 20)
    @Builder.Default
//    private List<RestaurantTable> tables = new ArrayList<>();
    private Set<RestaurantTable> tables = new LinkedHashSet<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
//    @SQLRestriction("deleted = false")
//    @BatchSize(size = 20)
    @Builder.Default
    private Set<OperatingHours> operatingHours = new LinkedHashSet<>();

    @OneToOne(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private ReservationRule reservationRule;

    @Column(name = "average_rating")
    @Builder.Default
    private Double averageRating = 0.0;

    @Column(name = "review_count")
    @Builder.Default
    private Integer reviewCount = 0;
}
