package com.devconnect.DevConnect.service;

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
import com.devconnect.DevConnect.service.Impl.ProjectServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @Test
    void createProject_assignsOwnerAndMembersAndDefaultsStatusToOpen() {
        Developer owner = new Developer(1L, "Riya", "riya@dev.io", "9999999991");
        Developer contributor = new Developer(2L, "Arjun", "arjun@dev.io", "9999999992");

        CreateProjectRequestDTO req = new CreateProjectRequestDTO();
        req.setTitle("DevConnect Hub");
        req.setDescription("Collaboration platform for developers");
        req.setOwnerId(1L);
        req.setMemberIds(List.of(2L));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperId("DevConnect Hub", 1L)).thenReturn(false);
        when(developerRepository.findAllById(any())).thenReturn(List.of(contributor));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setProjectId(100L);
            p.setCreatedAt(LocalDateTime.now());
            p.setUpdatedAt(LocalDateTime.now());
            return p;
        });

        ProjectResponseDTO resp = projectService.createProject(req);

        assertEquals(100L, resp.getId());
        assertEquals(ProjectStatus.OPEN, resp.getStatus());
        assertEquals(1L, resp.getOwner().getId());
        assertEquals(2, resp.getMemberCount());
        assertEquals(MemberRole.OWNER, resp.getMembers().get(0).getRole());
        assertEquals(MemberRole.CONTRIBUTOR, resp.getMembers().get(1).getRole());
    }

    @Test
    void createProject_throwsDuplicateWhenOwnerAlreadyHasTitle() {
        Developer owner = new Developer(1L, "Riya", "riya@dev.io", "9999999991");
        CreateProjectRequestDTO req = new CreateProjectRequestDTO();
        req.setTitle("DevConnect Hub");
        req.setDescription("Collaboration platform");
        req.setOwnerId(1L);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperId("DevConnect Hub", 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> projectService.createProject(req));
    }

    @Test
    void replaceProject_updatesAllFieldsAndReplacesMembers() {
        Developer owner = new Developer(1L, "Riya", "riya@dev.io", "9999999991");
        Developer oldMemberDev = new Developer(2L, "Arjun", "arjun@dev.io", "9999999992");
        Developer newMemberDev = new Developer(3L, "Meera", "meera@dev.io", "9999999993");

        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setTitle("Old Title");
        existing.setDescription("Old Desc");
        existing.setStatus(ProjectStatus.OPEN);
        existing.setOwner(owner);
        existing.setCreatedAt(LocalDateTime.of(2026, 1, 1, 9, 0));

        ProjectMember pmOwner = new ProjectMember();
        pmOwner.setProject(existing);
        pmOwner.setDeveloper(owner);
        pmOwner.setMemberRole(MemberRole.OWNER);
        ProjectMember pmOld = new ProjectMember();
        pmOld.setProject(existing);
        pmOld.setDeveloper(oldMemberDev);
        pmOld.setMemberRole(MemberRole.CONTRIBUTOR);
        existing.getMembers().add(pmOwner);
        existing.getMembers().add(pmOld);

        UpdateProjectRequestDTO put = new UpdateProjectRequestDTO();
        put.setTitle("New Title");
        put.setDescription("New Desc");
        put.setStatus(ProjectStatus.IN_PROGRESS);
        put.setOwnerId(1L);
        put.setMemberIds(List.of(3L));

        when(projectRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(existing));
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot("New Title", 1L, 10L))
                .thenReturn(false);
        when(developerRepository.findAllById(any())).thenReturn(List.of(newMemberDev));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO resp = projectService.replaceProject(10L, put);

        assertEquals("New Title", resp.getTitle());
        assertEquals(ProjectStatus.IN_PROGRESS, resp.getStatus());
        assertEquals(2, resp.getMemberCount());
        assertTrue(resp.getMembers().stream().anyMatch(m -> m.getDeveloperId().equals(3L)));
        assertFalse(resp.getMembers().stream().anyMatch(m -> m.getDeveloperId().equals(2L)));
    }

    @Test
    void updateProject_patchLeavesUntouchedFieldsUnchanged() {
        Developer owner = new Developer(1L, "Riya", "riya@dev.io", "9999999991");
        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setTitle("Original Title");
        existing.setDescription("Original Desc");
        existing.setStatus(ProjectStatus.OPEN);
        existing.setOwner(owner);

        PatchProjectRequestDTO patch = new PatchProjectRequestDTO();
        patch.setStatus(ProjectStatus.COMPLETED);

        when(projectRepository.findByIdWithDetails(10L)).thenReturn(Optional.of(existing));
        when(projectRepository.existsByTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot("Original Title", 1L, 10L))
                .thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO resp = projectService.updateProject(10L, patch);

        assertEquals("Original Title", resp.getTitle());
        assertEquals("Original Desc", resp.getDescription());
        assertEquals(ProjectStatus.COMPLETED, resp.getStatus());
    }

    @Test
    void getProjectsByDeveloperId_throwsNotFoundWhenDeveloperMissing() {
        when(developerRepository.existsById(999L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectsByDeveloperId(999L));
    }

    @Test
    void searchProjectsBySkill_delegatesToRepositoryAndReturnsMatches() {
        Developer owner = new Developer(1L, "Riya", "riya@dev.io", "9999999991");
        Project project = new Project();
        project.setProjectId(5L);
        project.setTitle("Java Platform");
        project.setDescription("Spring API");
        project.setStatus(ProjectStatus.OPEN);
        project.setOwner(owner);

        when(projectRepository.findProjectsBySkill("Java")).thenReturn(List.of(project));

        List<ProjectResponseDTO> results = projectService.searchProjectsBySkill("Java", null);
        assertEquals(1, results.size());
        assertEquals("Java Platform", results.get(0).getTitle());
    }
}
