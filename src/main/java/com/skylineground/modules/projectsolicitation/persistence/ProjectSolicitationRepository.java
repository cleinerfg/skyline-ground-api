package com.skylineground.modules.projectsolicitation.persistence;

import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ProjectSolicitationRepository extends JpaRepository<ProjectSolicitation, UUID> {

    @Query("""
            SELECT CASE WHEN COUNT(ps) > 0 THEN true ELSE false END
            FROM ProjectSolicitation ps
            WHERE ps.user.id = :userId
              AND ps.project.id = :projectId
              AND ps.status = :status
            """)
    boolean existsByUserAndProjectAndStatus(
            @Param("userId") UUID userId,
            @Param("projectId") UUID projectId,
            @Param("status") ProjectSolicitationStatus status
    );

    Page<ProjectSolicitation> findAllByProjectId(UUID projectId, Pageable pageable);
}
