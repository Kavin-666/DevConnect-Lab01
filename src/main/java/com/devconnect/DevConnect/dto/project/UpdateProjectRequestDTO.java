package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Request DTO for full replacement of an existing Project (PUT /api/v1/projects/{id}).
 */
public class UpdateProjectRequestDTO {

    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private List<ProjectMemberRequestDTO> members;

    public UpdateProjectRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
    }
}
