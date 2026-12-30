package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.modules.project.provider.ProjectWritableProvider;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembership;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembershipFinder;
import com.skylineground.modules.projectmember.security.ProjectPermissionChecker;
import com.skylineground.modules.projectmember.service.AddProjectContributorService;
import com.skylineground.modules.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationAcceptedResponse;
import com.skylineground.modules.projectsolicitation.helper.ProjectSolicitationValidator;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import com.skylineground.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AcceptProjectSolicitationService {

    private final ProjectSolicitationRepository repository;
    private final ProjectMembershipFinder membershipFinder;
    private final ProjectSolicitationValidator solicitationValidator;
    private final ProjectPermissionChecker projectPermissionChecker;
    private final AddProjectContributorService addProjectContributorService;
    private final ProjectWritableProvider projectWritableProvider;
    private final UserReferenceProvider userReferenceProvider;
    private final ProjectSolicitationMapper mapper;

    @Transactional
    public ProjectSolicitationAcceptedResponse execute(UUID solicitationId, UUID reviewerId) {

        ProjectSolicitation solicitation = repository.findById(solicitationId)
                .orElseThrow(() -> AppException.resourceNotFound(
                        "Project Solicitation", solicitationId)
                );

        UUID projectId = solicitation.getProject().getId();
        projectWritableProvider.ensureWritable(projectId);
        solicitationValidator.checkStatusIsPending(solicitation);

        ProjectMembership membership = membershipFinder.findOrNull(reviewerId, projectId);
        projectPermissionChecker.checkCanReviewJoinSolicitation(membership);

        User reviewer = userReferenceProvider.provide(reviewerId);

        solicitation.accept(reviewer);

        ProjectSolicitation savedProjectSolicitation = repository.save(solicitation);

        UUID projectMemberId = addProjectContributorService.execute(
                savedProjectSolicitation.getProject(),
                savedProjectSolicitation.getUser(),
                savedProjectSolicitation.getReviewer()
        );

        return mapper.toAcceptedResponse(savedProjectSolicitation, projectMemberId);
    }
}
