package com.skylineground.modules.projectmember.persistence;

import com.skylineground.modules.projectmember.persistence.membership.ProjectMembership;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, UUID> {

    @Query("""
            SELECT pm.id
            FROM ProjectMember pm
            WHERE pm.user.id = :userId
              AND pm.project.id = :projectId
            """)
    Optional<UUID> findIdByUserIdAndProjectId(
            @Param("userId") UUID userId,
            @Param("projectId") UUID projectId
    );

    boolean existsByProjectIdAndUserId(UUID projectId, UUID userId);


    @Query("""
             SELECT pm.id, pm.user.id, pm.project.id, pm.role
             FROM ProjectMember pm
             WHERE pm.user.id = :userId
               AND pm.project.id = :projectId
            """)
    Optional<ProjectMembership> findMembershipByUserIdAndProjectId(
            @Param("userId") UUID userId,
            @Param("projectId") UUID projectId
    );

    Page<ProjectMember> findAllByProjectId(UUID projectId, Pageable pageable);
}
