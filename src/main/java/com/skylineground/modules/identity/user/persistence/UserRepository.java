package com.skylineground.modules.identity.user.persistence;

import com.skylineground.modules.identity.user.constant.SystemRole;
import com.skylineground.modules.identity.user.dto.UserResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsBySystemRole(SystemRole role);

    @Query("""
            SELECT u.id, u.name, u.email, u.createdAt
            FROM User u
            WHERE u.id = :id
            """)
    Optional<UserResponse> findSummaryById(@Param("id") UUID id);
}
