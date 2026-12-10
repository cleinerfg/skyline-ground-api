
package com.skylineground.modules.identity.user.persistence;

import com.skylineground.modules.identity.user.constant.SystemRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "app_user")
public class User {

    @Id
    private UUID id;

    @NotNull
    @Setter
    @Column(nullable = false)
    private String name;

    @NotNull
    @Setter
    @Column(nullable = false, unique = true)
    private String email;

    @NotNull
    @Setter
    @Column(name = "password_hash", nullable = false)
    private String password;

    @NotNull
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "system_role", nullable = false, columnDefinition = "system_role")
    private SystemRole systemRole = SystemRole.MEMBER;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Builder
    public User(UUID id, String name, String email, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public static User createAdmin(UUID id, String name, String email, String password) {
        User user = new User();
        user.id = id;
        user.name = name;
        user.email = email;
        user.password = password;
        user.systemRole = SystemRole.ADMIN;
        return user;
    }
}
