package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectMember;

import java.time.LocalDateTime;

/**
 * Bounded summary DTO for a ProjectMember inside {@link ProjectResponseDTO}.
 */
public class MemberSummaryDTO {

    private Long developerId;
    private String developerName;
    private MemberRole role;
    private LocalDateTime joinedAt;

    public MemberSummaryDTO() {
    }

    public static MemberSummaryDTO from(ProjectMember member) {
        MemberSummaryDTO summary = new MemberSummaryDTO();
        summary.developerId = member.getDeveloper().getDeveloperId();
        summary.developerName = member.getDeveloper().getName();
        summary.role = member.getMemberRole();
        summary.joinedAt = member.getJoinedAt();
        return summary;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public MemberRole getRole() {
        return role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
