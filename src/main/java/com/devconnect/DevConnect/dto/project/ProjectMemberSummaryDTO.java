package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;

import java.time.LocalDateTime;

public class ProjectMemberSummaryDTO {

    private Long developerId;
    private String developerName;
    private String developerEmail;
    private MemberRole memberRole;
    private LocalDateTime joinedAt;

    public ProjectMemberSummaryDTO() {
    }

    public ProjectMemberSummaryDTO(
            Long developerId,
            String developerName,
            String developerEmail,
            MemberRole memberRole,
            LocalDateTime joinedAt) {
        this.developerId = developerId;
        this.developerName = developerName;
        this.developerEmail = developerEmail;
        this.memberRole = memberRole;
        this.joinedAt = joinedAt;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public void setDeveloperName(String developerName) {
        this.developerName = developerName;
    }

    public String getDeveloperEmail() {
        return developerEmail;
    }

    public void setDeveloperEmail(String developerEmail) {
        this.developerEmail = developerEmail;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(MemberRole memberRole) {
        this.memberRole = memberRole;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
