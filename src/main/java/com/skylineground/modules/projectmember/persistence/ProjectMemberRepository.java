package com.skylineground.modules.projectmember.persistence;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, UUID> {

    @Query("""
            SELECT pm.role
            FROM ProjectMember pm
            WHERE pm.project.id = :projectId
              AND pm.user.id = :userId
            """)
    Optional<ProjectRole> findRoleByProjectIdAndUserId(
            @Param("projectId") UUID projectId,
            @Param("userId") UUID userId
    );

    boolean existsByProjectIdAndUserId(UUID projectId, UUID userId);

    Optional<ProjectMember> findByProjectIdAndUserId(UUID projectId, UUID userId);
}
