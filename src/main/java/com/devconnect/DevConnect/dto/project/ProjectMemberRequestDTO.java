package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;

public class ProjectMemberRequestDTO {

    private Long developerId;
    private MemberRole memberRole;

    public ProjectMemberRequestDTO() {
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public MemberRole getMemberRole() {
        return memberRole;
    }

    public void setMemberRole(MemberRole memberRole) {
        this.memberRole = memberRole;
    }
}
