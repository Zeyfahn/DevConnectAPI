package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for full replacement (PUT) of an existing Project.
 * All core fields (title, description, status, ownerId) are required;
 * memberIds replaces the contributor membership set (owner remains OWNER).
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(min = 3, max = 200, message = "Project title must be between 3 and 200 characters")
    private String title;

    @NotBlank(message = "Project description is required and must not be blank")
    @Size(max = 2000, message = "Project description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Project status is required")
    private ProjectStatus status;

    @NotNull(message = "Owner developer ID is required")
    @Positive(message = "Owner developer ID must be positive")
    private Long ownerId;

    private List<@NotNull @Positive Long> memberIds;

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

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}
