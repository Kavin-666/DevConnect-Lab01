package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectMemberSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Maps between Project entities and Project DTOs.
 */
@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public ProjectResponseDTO toResponseDTO(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setOwner(project.getOwner() != null ? developerMapper.toSummaryDTO(project.getOwner()) : null);
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());

        List<ProjectMemberSummaryDTO> memberDTOs = project.getMembers() == null
                ? Collections.emptyList()
                : project.getMembers().stream()
                        .map(this::toMemberSummaryDTO)
                        .toList();
        dto.setMembers(memberDTOs);
        return dto;
    }

    private ProjectMemberSummaryDTO toMemberSummaryDTO(ProjectMember member) {
        return new ProjectMemberSummaryDTO(
                member.getDeveloper().getDeveloperId(),
                member.getDeveloper().getName(),
                member.getDeveloper().getEmail(),
                member.getMemberRole(),
                member.getJoinedAt()
        );
    }
}
