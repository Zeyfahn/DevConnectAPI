package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Response DTO representing a Project at the API boundary.
 * Uses bounded {@link DeveloperSummaryDTO} and {@link MemberSummaryDTO} objects
 * instead of exposing nested JPA entity graphs.
 */
public class ProjectResponseDTO {

    private Long id;
    private String title;
    private String description;
    private ProjectStatus status;
    private DeveloperSummaryDTO owner;
    private List<MemberSummaryDTO> members;
    private int memberCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {
    }

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.id = project.getProjectId();
        response.title = project.getTitle();
        response.description = project.getDescription();
        response.status = project.getStatus();
        response.owner = project.getOwner() != null
                ? DeveloperSummaryDTO.from(project.getOwner())
                : null;

        if (project.getMembers() != null) {
            response.members = project.getMembers()
                    .stream()
                    .map(MemberSummaryDTO::from)
                    .collect(Collectors.toList());
            response.memberCount = response.members.size();
        } else {
            response.members = List.of();
            response.memberCount = 0;
        }

        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public List<MemberSummaryDTO> getMembers() {
        return members;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
