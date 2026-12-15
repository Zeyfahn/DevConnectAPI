package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Developer;

/**
 * Bounded summary DTO for referencing a Developer inside Project responses
 * without exposing nested entity graphs.
 */
public class DeveloperSummaryDTO {

    private Long id;
    private String name;
    private String email;

    public DeveloperSummaryDTO() {
    }

    public static DeveloperSummaryDTO from(Developer developer) {
        DeveloperSummaryDTO summary = new DeveloperSummaryDTO();
        summary.id = developer.getDeveloperId();
        summary.name = developer.getName();
        summary.email = developer.getEmail();
        return summary;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
