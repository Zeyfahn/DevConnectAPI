package com.devconnect.DevConnect.service.Impl;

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
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAllWithSkills()
                .stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = developerRepository.findByIdWithSkills(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    public List<DeveloperResponseDTO> searchDevelopers(String skill, String name) {
        boolean hasSkill = skill != null && !skill.isBlank();
        boolean hasName = name != null && !name.isBlank();

        List<Developer> matches;
        if (hasSkill && hasName) {
            matches = developerRepository.findDevelopersBySkillAndName(skill.trim(), name.trim());
        } else if (hasSkill) {
            matches = developerRepository.findDevelopersBySkill(skill.trim());
        } else if (hasName) {
            matches = developerRepository.findByNameContainingIgnoreCase(name.trim());
        } else {
            matches = developerRepository.findAllWithSkills();
        }

        return matches.stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        String email = requestDTO.getEmail().trim();
        String phone = requestDTO.getPhoneNumber().trim();
        String githubUrl = normalizeOptional(requestDTO.getGitHubUrl());
        String linkedinUrl = normalizeOptional(requestDTO.getLinkedInUrl());

        checkDuplicatesForCreate(email, phone, githubUrl, linkedinUrl);

        Developer developer = new Developer();
        developer.setName(requestDTO.getName().trim());
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(requestDTO.getBio().trim());
        developer.setCity(normalizeOptional(requestDTO.getCity()));
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubInURL(githubUrl);
        developer.setLinkedInURL(linkedinUrl);
        developer.setSkills(resolveSkills(requestDTO.getSkillIds()));

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer existing = developerRepository.findByIdWithSkills(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));

        String email = requestDTO.getEmail().trim();
        String phone = requestDTO.getPhoneNumber().trim();
        String githubUrl = normalizeOptional(requestDTO.getGitHubUrl());
        String linkedinUrl = normalizeOptional(requestDTO.getLinkedInUrl());

        checkDuplicatesForUpdate(developerId, email, phone, githubUrl, linkedinUrl);

        // Full replacement preserves developerId and createdAt; optional fields become null/empty if omitted.
        existing.setName(requestDTO.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phone);
        existing.setBio(requestDTO.getBio().trim());
        existing.setCity(normalizeOptional(requestDTO.getCity()));
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        existing.setGithubInURL(githubUrl);
        existing.setLinkedInURL(linkedinUrl);
        existing.setSkills(resolveSkills(requestDTO.getSkillIds()));

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer existing = developerRepository.findByIdWithSkills(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));

        if (requestDTO.getName() != null) {
            if (requestDTO.getName().isBlank()) {
                throw new IllegalArgumentException("Name must not be blank");
            }
            existing.setName(requestDTO.getName().trim());
        }

        if (requestDTO.getEmail() != null) {
            if (requestDTO.getEmail().isBlank()) {
                throw new IllegalArgumentException("Email must not be blank");
            }
            String email = requestDTO.getEmail().trim();
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
                throw new DuplicateResourceException("Email already registered: " + email);
            }
            existing.setEmail(email);
        }

        if (requestDTO.getPhoneNumber() != null) {
            if (requestDTO.getPhoneNumber().isBlank()) {
                throw new IllegalArgumentException("Phone number must not be blank");
            }
            String phone = requestDTO.getPhoneNumber().trim();
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new DuplicateResourceException("Phone number already registered: " + phone);
            }
            existing.setPhoneNumber(phone);
        }

        if (requestDTO.getBio() != null) {
            if (requestDTO.getBio().isBlank()) {
                throw new IllegalArgumentException("Bio must not be blank");
            }
            existing.setBio(requestDTO.getBio().trim());
        }

        if (requestDTO.getCity() != null) {
            existing.setCity(normalizeOptional(requestDTO.getCity()));
        }

        if (requestDTO.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }

        if (requestDTO.getGitHubUrl() != null) {
            String githubUrl = normalizeOptional(requestDTO.getGitHubUrl());
            if (githubUrl != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(githubUrl, developerId)) {
                throw new DuplicateResourceException("GitHub URL already registered: " + githubUrl);
            }
            existing.setGithubInURL(githubUrl);
        }

        if (requestDTO.getLinkedInUrl() != null) {
            String linkedinUrl = normalizeOptional(requestDTO.getLinkedInUrl());
            if (linkedinUrl != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedinUrl, developerId)) {
                throw new DuplicateResourceException("LinkedIn URL already registered: " + linkedinUrl);
            }
            existing.setLinkedInURL(linkedinUrl);
        }

        if (requestDTO.getSkillIds() != null) {
            existing.setSkills(resolveSkills(requestDTO.getSkillIds()));
        }

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public void deleteDeveloper(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        developerRepository.deleteById(developerId);
    }

    private void checkDuplicatesForCreate(String email, String phone, String githubUrl, String linkedinUrl) {
        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }
        if (developerRepository.existsByPhoneNumber(phone)) {
            throw new DuplicateResourceException("Phone number already registered: " + phone);
        }
        if (githubUrl != null && developerRepository.existsByGithubInURL(githubUrl)) {
            throw new DuplicateResourceException("GitHub URL already registered: " + githubUrl);
        }
        if (linkedinUrl != null && developerRepository.existsByLinkedInURL(linkedinUrl)) {
            throw new DuplicateResourceException("LinkedIn URL already registered: " + linkedinUrl);
        }
    }

    private void checkDuplicatesForUpdate(Long developerId, String email, String phone, String githubUrl, String linkedinUrl) {
        if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
            throw new DuplicateResourceException("Phone number already registered: " + phone);
        }
        if (githubUrl != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(githubUrl, developerId)) {
            throw new DuplicateResourceException("GitHub URL already registered: " + githubUrl);
        }
        if (linkedinUrl != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedinUrl, developerId)) {
            throw new DuplicateResourceException("LinkedIn URL already registered: " + linkedinUrl);
        }
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        List<Skill> found = skillRepository.findAllById(uniqueIds);
        if (found.size() != uniqueIds.size()) {
            throw new ResourceNotFoundException("One or more referenced skills were not found");
        }
        return found;
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
