package com.skylineground.modules.project.persistence;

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
}
