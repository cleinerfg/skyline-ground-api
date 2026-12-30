package com.skylineground.modules.project.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    @Query("""
            SELECT p.id FROM Project p
            WHERE p.creator.id = :creatorId
              AND lower(p.name) = lower(:name)
              AND p.startDate = :startDate
            """)
    Optional<UUID> findDuplicate(
            @Param("creatorId") UUID creatorId,
            @Param("name") String name,
            @Param("startDate") LocalDate startDate
    );

    @Query("""
            SELECT CASE WHEN p.endDate IS NULL THEN true ELSE false END
            FROM Project p
            WHERE p.id = :id
            """)
    Optional<Boolean> isActiveById(@Param("id") UUID id);

    @Query("""
            SELECT p
            FROM Project p
            WHERE p.endDate IS NULL
              AND NOT EXISTS (
                  SELECT pm.id
                  FROM ProjectMember pm
                  WHERE pm.project.id = p.id
                    AND pm.user.id = :userId
              )
            """)
    Page<Project> findAllAvailableForUser(
            @Param("userId") UUID userId,
            Pageable pageable
    );
}
