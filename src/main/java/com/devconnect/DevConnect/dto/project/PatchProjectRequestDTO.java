package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of an existing Project.
 *
 * Contract:
 * - Omitted fields remain unchanged.
 * - Explicit null values are treated the same as omitted fields (existing values
 *   are preserved); to replace all fields/members, use PUT full replacement.
 */
public class PatchProjectRequestDTO {

    @Size(min = 3, max = 200, message = "Project title must be between 3 and 200 characters")
    private String title;

    @Size(min = 1, max = 2000, message = "Project description must be between 1 and 2000 characters")
    private String description;

    private ProjectStatus status;

    @Positive(message = "Owner developer ID must be positive")
    private Long ownerId;

    private List<@NotNull @Positive Long> memberIds;

    public PatchProjectRequestDTO() {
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
