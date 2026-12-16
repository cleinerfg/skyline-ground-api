package com.skylineground.modules.projectmemberrolehistory.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProjectMemberRoleHistoryRepository extends JpaRepository<ProjectMemberRoleHistory, UUID> {
}
