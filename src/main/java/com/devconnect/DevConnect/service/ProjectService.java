package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Service contract for Project operations.
 */
public interface ProjectService {

    ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO);

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long projectId);

    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO);

    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO);

    List<ProjectResponseDTO> searchProjectsBySkill(String skill, ProjectStatus status);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    void deleteProject(Long projectId);
}
