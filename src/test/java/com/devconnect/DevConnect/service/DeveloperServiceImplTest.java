package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.Impl.DeveloperServiceImpl;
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
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private DeveloperServiceImpl developerService;

    @Test
    void addDeveloper_persistsResolvedSkillsAndReturnsDto() {
        Skill java = new Skill("Java", "Backend");
        java.setSkillId(1L);

        CreateDeveloperRequestDTO req = new CreateDeveloperRequestDTO(
                "Riya Sharma",
                "riya@devconnect.io",
                "+91 9876543210",
                "Backend engineer",
                "Bengaluru",
                3.5,
                "https://github.com/riya",
                "https://linkedin.com/in/riya",
                List.of(1L)
        );

        when(developerRepository.existsByEmailIgnoreCase("riya@devconnect.io")).thenReturn(false);
        when(developerRepository.existsByPhoneNumber("+91 9876543210")).thenReturn(false);
        when(developerRepository.existsByGithubInURL("https://github.com/riya")).thenReturn(false);
        when(developerRepository.existsByLinkedInURL("https://linkedin.com/in/riya")).thenReturn(false);
        when(skillRepository.findAllById(any())).thenReturn(List.of(java));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> {
            Developer d = inv.getArgument(0);
            d.setDeveloperId(10L);
            d.setCreatedAt(LocalDateTime.now());
            d.setUpdatedAt(LocalDateTime.now());
            return d;
        });

        DeveloperResponseDTO resp = developerService.addDeveloper(req);

        assertEquals(10L, resp.getId());
        assertEquals("Riya Sharma", resp.getName());
        assertEquals("Bengaluru", resp.getCity());
        assertEquals(List.of("Java"), resp.getSkills());
    }

    @Test
    void addDeveloper_throwsDuplicateWhenEmailExists() {
        CreateDeveloperRequestDTO req = new CreateDeveloperRequestDTO();
        req.setName("Riya");
        req.setEmail("riya@devconnect.io");
        req.setPhoneNumber("9876543210");
        req.setBio("Bio");
        req.setYearsOfExperience(2.0);

        when(developerRepository.existsByEmailIgnoreCase("riya@devconnect.io")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> developerService.addDeveloper(req));
        verify(developerRepository, never()).save(any());
    }

    @Test
    void replaceDeveloper_preservesIdAndCreatedAtAndClearsOmittedOptionalFields() {
        LocalDateTime created = LocalDateTime.of(2026, 1, 1, 10, 0);
        Developer existing = new Developer(1L, "Old Name", "old@dev.io", "1111111111");
        existing.setBio("Old bio");
        existing.setCity("Delhi");
        existing.setCreatedAt(created);
        Skill java = new Skill("Java", "Backend");
        java.setSkillId(1L);
        existing.setSkills(List.of(java));

        UpdateDeveloperRequestDTO put = new UpdateDeveloperRequestDTO();
        put.setName("New Name");
        put.setEmail("new@dev.io");
        put.setPhoneNumber("2222222222");
        put.setBio("New bio");
        put.setYearsOfExperience(5.0);

        when(developerRepository.findByIdWithSkills(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot("new@dev.io", 1L)).thenReturn(false);
        when(developerRepository.existsByPhoneNumberAndDeveloperIdNot("2222222222", 1L)).thenReturn(false);
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO resp = developerService.replaceDeveloper(1L, put);

        assertEquals(1L, resp.getId());
        assertEquals("New Name", resp.getName());
        assertNull(resp.getCity());
        assertTrue(resp.getSkills().isEmpty());
        assertEquals(created, resp.getCreatedAt());
    }

    @Test
    void updateDeveloper_patchLeavesUntouchedFieldsUnchanged() {
        Developer existing = new Developer(1L, "Riya", "riya@dev.io", "9876543210");
        existing.setBio("Original bio");
        existing.setCity("Bengaluru");
        existing.setYearsOfExperience(3.0);
        Skill java = new Skill("Java", "Backend");
        java.setSkillId(1L);
        existing.setSkills(List.of(java));

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setBio("Updated bio only");

        when(developerRepository.findByIdWithSkills(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO resp = developerService.updateDeveloper(1L, patch);

        assertEquals("Riya", resp.getName());
        assertEquals("riya@dev.io", resp.getEmail());
        assertEquals("Bengaluru", resp.getCity());
        assertEquals("Updated bio only", resp.getBio());
        assertEquals(List.of("Java"), resp.getSkills());
    }

    @Test
    void getDeveloperByID_throwsNotFoundForUnknownId() {
        when(developerRepository.findByIdWithSkills(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> developerService.getDeveloperByID(999L));
    }

    @Test
    void searchDevelopers_returnsEmptyListWhenSkillHasNoMatches() {
        when(developerRepository.findDevelopersBySkill("Rust")).thenReturn(List.of());
        List<DeveloperResponseDTO> results = developerService.searchDevelopers("Rust", null);
        assertTrue(results.isEmpty());
    }
}
