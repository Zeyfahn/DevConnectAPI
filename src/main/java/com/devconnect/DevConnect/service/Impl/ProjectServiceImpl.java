package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        String title = requestDTO.getTitle().trim();
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId(), "Owner developer not found with id: ");

        if (projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            throw new DuplicateResourceException(
                    "Project with title '" + title + "' already exists for owner id: " + owner.getDeveloperId());
        }

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(requestDTO.getDescription().trim());
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);

        syncProjectMembers(project, owner, requestDTO.getMemberIds());

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAllWithDetails()
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = projectRepository.findByIdWithDetails(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project existing = projectRepository.findByIdWithDetails(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        String title = requestDTO.getTitle().trim();
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId(), "Owner developer not found with id: ");

        if (projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, owner.getDeveloperId(), projectId)) {
            throw new DuplicateResourceException(
                    "Project with title '" + title + "' already exists for owner id: " + owner.getDeveloperId());
        }

        existing.setTitle(title);
        existing.setDescription(requestDTO.getDescription().trim());
        existing.setStatus(requestDTO.getStatus());
        existing.setOwner(owner);

        syncProjectMembers(existing, owner, requestDTO.getMemberIds());

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project existing = projectRepository.findByIdWithDetails(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        Developer targetOwner = existing.getOwner();
        if (requestDTO.getOwnerId() != null) {
            targetOwner = findDeveloperOrThrow(requestDTO.getOwnerId(), "Owner developer not found with id: ");
        }

        String targetTitle = existing.getTitle();
        if (requestDTO.getTitle() != null) {
            if (requestDTO.getTitle().isBlank()) {
                throw new IllegalArgumentException("Project title must not be blank");
            }
            targetTitle = requestDTO.getTitle().trim();
        }

        if (projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                targetTitle, targetOwner.getDeveloperId(), projectId)) {
            throw new DuplicateResourceException(
                    "Project with title '" + targetTitle + "' already exists for owner id: " + targetOwner.getDeveloperId());
        }

        existing.setTitle(targetTitle);

        if (requestDTO.getDescription() != null) {
            if (requestDTO.getDescription().isBlank()) {
                throw new IllegalArgumentException("Project description must not be blank");
            }
            existing.setDescription(requestDTO.getDescription().trim());
        }

        if (requestDTO.getStatus() != null) {
            existing.setStatus(requestDTO.getStatus());
        }

        boolean ownerChanged = requestDTO.getOwnerId() != null
                && !targetOwner.getDeveloperId().equals(existing.getOwner().getDeveloperId());
        existing.setOwner(targetOwner);

        if (requestDTO.getMemberIds() != null) {
            syncProjectMembers(existing, targetOwner, requestDTO.getMemberIds());
        } else if (ownerChanged) {
            // Preserve existing contributors while promoting the new owner
            List<Long> currentMemberIds = existing.getMembers().stream()
                    .map(pm -> pm.getDeveloper().getDeveloperId())
                    .collect(Collectors.toList());
            syncProjectMembers(existing, targetOwner, currentMemberIds);
        }

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    public List<ProjectResponseDTO> searchProjectsBySkill(String skill, ProjectStatus status) {
        List<Project> matches;
        if (skill != null && !skill.isBlank()) {
            matches = projectRepository.findProjectsBySkill(skill.trim());
            if (status != null) {
                matches = matches.stream()
                        .filter(p -> p.getStatus() == status)
                        .collect(Collectors.toList());
            }
        } else if (status != null) {
            matches = projectRepository.findByStatus(status);
        } else {
            matches = projectRepository.findAllWithDetails();
        }

        return matches.stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        projectRepository.deleteById(projectId);
    }

    private Developer findDeveloperOrThrow(Long developerId, String messagePrefix) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(messagePrefix + developerId));
    }

    /**
     * Synchronizes {@code project.getMembers()} in place so existing ProjectMember rows
     * are updated or removed cleanly without violating the (project_id, developer_id)
     * unique constraint during Hibernate flush.
     */
    private void syncProjectMembers(Project project, Developer owner, List<Long> requestedMemberIds) {
        Map<Long, MemberRole> desiredRoles = new LinkedHashMap<>();
        desiredRoles.put(owner.getDeveloperId(), MemberRole.OWNER);

        Set<Long> additionalIds = new LinkedHashSet<>();
        if (requestedMemberIds != null) {
            for (Long memberId : requestedMemberIds) {
                if (memberId != null && !memberId.equals(owner.getDeveloperId())) {
                    desiredRoles.putIfAbsent(memberId, MemberRole.CONTRIBUTOR);
                    additionalIds.add(memberId);
                }
            }
        }

        Map<Long, Developer> resolvedDevelopers = new LinkedHashMap<>();
        resolvedDevelopers.put(owner.getDeveloperId(), owner);
        if (!additionalIds.isEmpty()) {
            List<Developer> found = developerRepository.findAllById(additionalIds);
            if (found.size() != additionalIds.size()) {
                throw new ResourceNotFoundException("One or more referenced member developers were not found");
            }
            for (Developer dev : found) {
                resolvedDevelopers.put(dev.getDeveloperId(), dev);
            }
        }

        Iterator<ProjectMember> iterator = project.getMembers().iterator();
        while (iterator.hasNext()) {
            ProjectMember existingMember = iterator.next();
            Long devId = existingMember.getDeveloper().getDeveloperId();
            MemberRole desiredRole = desiredRoles.remove(devId);
            if (desiredRole == null) {
                iterator.remove();
            } else {
                existingMember.setMemberRole(desiredRole);
            }
        }

        for (Map.Entry<Long, MemberRole> entry : desiredRoles.entrySet()) {
            ProjectMember newMember = new ProjectMember();
            newMember.setProject(project);
            newMember.setDeveloper(resolvedDevelopers.get(entry.getKey()));
            newMember.setMemberRole(entry.getValue());
            project.getMembers().add(newMember);
        }
    }
}
