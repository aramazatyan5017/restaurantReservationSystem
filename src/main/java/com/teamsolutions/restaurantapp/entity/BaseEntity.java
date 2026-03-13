package com.teamsolutions.restaurantapp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * @author aram.azatyan | 3/9/2026 4:05 PM
 */
@Getter
@Setter
@MappedSuperclass
//@SoftDelete(columnName = "deleted") //-- decided not to use this, because with this, you can't have FetchType.LAZY, so instead went with manual soft deleting
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    //-- will also be filled during creation (helps with a null pointer)
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    //-- need to comment this for @SoftDelete
    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;
}
