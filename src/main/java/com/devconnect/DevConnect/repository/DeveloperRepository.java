package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link Developer} persistence and query operations.
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    Optional<Developer> findByEmail(String email);

    Optional<Developer> findByEmailIgnoreCase(String email);

    List<Developer> findByEmailContaining(String domainName);

    List<Developer> findByNameContainingIgnoreCase(String name);

    Optional<Developer> findByPhoneNumber(String phoneNumber);

    Optional<Developer> findByEmailOrPhoneNumber(String email, String phoneNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByGithubInURL(String githubInURL);

    boolean existsByLinkedInURL(String linkedInURL);

    boolean existsByEmailIgnoreCaseAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    boolean existsByGithubInURLAndDeveloperIdNot(String githubInURL, Long developerId);

    boolean existsByLinkedInURLAndDeveloperIdNot(String linkedInURL, Long developerId);

    @Query("SELECT DISTINCT d FROM Developer d LEFT JOIN FETCH d.skills")
    List<Developer> findAllWithSkills();

    @Query("SELECT d FROM Developer d LEFT JOIN FETCH d.skills WHERE d.developerId = :id")
    Optional<Developer> findByIdWithSkills(@Param("id") Long id);

    /**
     * Finds distinct developers who possess a skill matching {@code skillName} (case-insensitive).
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skillName);

    /**
     * Finds distinct developers matching both a skill name and a name fragment (case-insensitive).
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName) " +
            "AND LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Developer> findDevelopersBySkillAndName(
            @Param("skillName") String skillName,
            @Param("name") String name
    );
}
