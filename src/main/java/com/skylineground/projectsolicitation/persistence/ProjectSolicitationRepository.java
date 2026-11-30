package com.skylineground.projectsolicitation.persistence;

import com.skylineground.projectsolicitation.constant.ProjectSolicitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ProjectSolicitationRepository extends JpaRepository<ProjectSolicitation, Long> {

    Optional<ProjectSolicitation> findByExternalId(UUID externalId);

    @Query("""
            SELECT CASE WHEN COUNT(ps) > 0 THEN true ELSE false END
            FROM ProjectSolicitation ps
            WHERE ps.user.id = :userId
              AND ps.project.id = :projectId
              AND ps.status = :status
            """)
    boolean existsByUserAndProjectAndStatus(
            Long userId,
            Long projectId,
            ProjectSolicitationStatus status
    );
}
