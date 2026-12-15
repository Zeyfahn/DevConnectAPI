package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;

import java.util.List;

/**
 * Service contract for Skill operations.
 */
public interface SkillService {

    SkillResponseDTO createSkill(CreateSkillRequestDTO requestDTO);

    List<SkillResponseDTO> getAllSkills();
}
