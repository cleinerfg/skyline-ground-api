package com.skylineground.modules.projectmember;

import com.skylineground.modules.projectmember.dto.ProjectMemberResponse;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import org.springframework.stereotype.Component;

@Component
public class ProjectMemberMapper {

    public ProjectMemberResponse toResponse(ProjectMember entity) {
        return ProjectMemberResponse.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
                .projectId(entity.getProject().getId())
                .role(entity.getRole())
                .adderId(entity.getAdder().getId())
                .build();
    }
}
