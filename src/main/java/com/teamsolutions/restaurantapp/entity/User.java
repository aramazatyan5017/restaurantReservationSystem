package com.teamsolutions.restaurantapp.entity;

import com.teamsolutions.restaurantapp.entity.enums.Language;
import com.teamsolutions.restaurantapp.entity.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/**
 * @author aram.azatyan | 3/9/2026 4:03 PM
 */
@Entity
@Table(name = "rb_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE rb_user SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class User extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_language", nullable = false)
    @Builder.Default
    private Language preferredLanguage = Language.EN;

    @Column(name = "no_show_count", nullable = false)
    @Builder.Default
    private int noShowCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Column(name = "password_reset_token")
    private String passwordResetToken;
}
