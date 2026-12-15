package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ControllerContractsTest {

    @Mock
    private DeveloperService developerService;

    @Mock
    private ProjectService projectService;

    private MockMvc developerMockMvc;
    private MockMvc projectMockMvc;

    @BeforeEach
    void setUp() {
        developerMockMvc = MockMvcBuilders
                .standaloneSetup(new DeveloperController(developerService, projectService))
                .build();
        projectMockMvc = MockMvcBuilders
                .standaloneSetup(new ProjectController(projectService))
                .build();
    }

    @Test
    void createDeveloper_returns201AndDtoShapeWithoutNestedEntities() throws Exception {
        Developer dev = new Developer(1L, "Riya Sharma", "riya@dev.io", "9876543210");
        dev.setBio("Backend engineer");
        dev.setYearsOfExperience(3.0);
        Skill java = new Skill("Java", "Backend");
        java.setSkillId(1L);
        dev.setSkills(List.of(java));

        when(developerService.addDeveloper(any())).thenReturn(DeveloperResponseDTO.from(dev));

        String body = """
                {
                  "name": "Riya Sharma",
                  "email": "riya@dev.io",
                  "phoneNumber": "+91 9876543210",
                  "bio": "Backend engineer",
                  "yearsOfExperience": 3.0,
                  "skillIds": [1]
                }
                """;

        developerMockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.skills[0]").value("Java"))
                .andExpect(jsonPath("$.ownedProjects").doesNotExist())
                .andExpect(jsonPath("$.enrolledProjects").doesNotExist());
    }

    @Test
    void createDeveloper_duplicateReturns409Conflict() throws Exception {
        when(developerService.addDeveloper(any()))
                .thenThrow(new DuplicateResourceException("Email already registered"));

        String body = """
                {
                  "name": "Riya Sharma",
                  "email": "riya@dev.io",
                  "phoneNumber": "9876543210",
                  "bio": "Backend engineer",
                  "yearsOfExperience": 3.0
                }
                """;

        developerMockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Email already registered"));
    }

    @Test
    void getDeveloperById_unknownReturns404() throws Exception {
        when(developerService.getDeveloperByID(999L))
                .thenThrow(new ResourceNotFoundException("Developer not found with id: 999"));

        developerMockMvc.perform(get("/api/v1/developers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Developer not found with id: 999"));
    }

    @Test
    void patchDeveloper_bindsPathIdAndRequestBody() throws Exception {
        Developer dev = new Developer(1L, "Riya Sharma", "riya@dev.io", "9876543210");
        dev.setBio("Updated bio");
        dev.setYearsOfExperience(3.0);

        when(developerService.updateDeveloper(eq(1L), any()))
                .thenReturn(DeveloperResponseDTO.from(dev));

        developerMockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\": \"Updated bio\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Updated bio"));
    }

    @Test
    void createAndFetchProject_returnsBoundedOwnerSummaryDto() throws Exception {
        Developer owner = new Developer(1L, "Riya Sharma", "riya@dev.io", "9876543210");
        Project project = new Project();
        project.setProjectId(5L);
        project.setTitle("DevConnect API");
        project.setDescription("Spring Boot backend");
        project.setStatus(ProjectStatus.OPEN);
        project.setOwner(owner);

        when(projectService.createProject(any())).thenReturn(ProjectResponseDTO.from(project));
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(ProjectResponseDTO.from(project)));

        String body = """
                {
                  "title": "DevConnect API",
                  "description": "Spring Boot backend",
                  "ownerId": 1
                }
                """;

        projectMockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.owner.id").value(1))
                .andExpect(jsonPath("$.owner.name").value("Riya Sharma"))
                .andExpect(jsonPath("$.owner.ownedProjects").doesNotExist());

        projectMockMvc.perform(get("/api/v1/projects/developer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5));
    }
}
