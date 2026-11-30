package com.skylineground.projectsolicitation.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProjectSolicitationRepository extends JpaRepository<ProjectSolicitation, Long> {

    Optional<ProjectSolicitation> findByExternalId(UUID externalId);
}
