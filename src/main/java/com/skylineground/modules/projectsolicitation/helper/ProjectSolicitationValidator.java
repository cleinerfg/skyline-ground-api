package com.skylineground.modules.projectsolicitation.helper;

import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.exception.ProjectSolicitationAlreadyPendingException;
import com.skylineground.modules.projectsolicitation.exception.ProjectSolicitationNotPendingException;
import com.skylineground.modules.projectsolicitation.exception.UserAlreadyProjectMemberException;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectSolicitationValidator {

    private final ProjectSolicitationRepository projectSolicitationRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public void checkStatusIsPending(ProjectSolicitation solicitation) {
        if (solicitation.getStatus() != ProjectSolicitationStatus.PENDING) {
            throw new ProjectSolicitationNotPendingException(solicitation.getId());
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void checkExistsAlreadyPending(UUID userId, UUID projectId) {
        boolean alreadyExists = projectSolicitationRepository.existsByUserAndProjectAndStatus(
                userId,
                projectId,
                ProjectSolicitationStatus.PENDING
        );

        if (alreadyExists) {
            throw new ProjectSolicitationAlreadyPendingException(projectId);
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void checkUserIsNotProjectMember(UUID userId, UUID projectId) {
        boolean alreadyMember = projectMemberRepository.existsByProjectIdAndUserId(
                projectId,
                userId
        );

        if (alreadyMember) {
            throw new UserAlreadyProjectMemberException(projectId);
        }
    }
}
