package com.devconnect.DevConnect.dto.skill;

import com.devconnect.DevConnect.model.Skill;

/**
 * Response DTO representing a Skill at the API boundary.
 */
public class SkillResponseDTO {

    private Long id;
    private String name;
    private String category;

    public SkillResponseDTO() {
    }

    public static SkillResponseDTO from(Skill skill) {
        SkillResponseDTO response = new SkillResponseDTO();
        response.id = skill.getSkillId();
        response.name = skill.getName();
        response.category = skill.getCategory();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }
}
