package com.skylineground.modules.project.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("""
            SELECT p.externalId FROM Project p
            WHERE p.creator.externalId = :creatorExternalId
              AND lower(p.name) = lower(:name)
              AND p.startDate = :startDate
            """)
    Optional<UUID> findDuplicate(
            UUID creatorExternalId,
            String name,
            LocalDate startDate
    );

    @Query("SELECT p.id FROM Project p WHERE p.externalId = :externalId")
    Optional<Long> findIdByExternalId(UUID externalId);
}
