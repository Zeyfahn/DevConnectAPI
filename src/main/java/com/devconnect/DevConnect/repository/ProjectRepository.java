package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link Project} persistence and relationship-based queries.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByStatus(ProjectStatus status);

    List<Project> findByOwnerDeveloperId(Long ownerId);

    boolean existsByTitleIgnoreCaseAndOwnerDeveloperId(String title, Long ownerId);

    boolean existsByTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(String title, Long ownerId, Long projectId);

    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN FETCH p.owner " +
            "LEFT JOIN FETCH p.members m " +
            "LEFT JOIN FETCH m.developer")
    List<Project> findAllWithDetails();

    @Query("SELECT p FROM Project p " +
            "LEFT JOIN FETCH p.owner " +
            "LEFT JOIN FETCH p.members m " +
            "LEFT JOIN FETCH m.developer " +
            "WHERE p.projectId = :id")
    Optional<Project> findByIdWithDetails(@Param("id") Long id);

    /**
     * Finds distinct projects where the developer is either the project owner
     * or a registered ProjectMember.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId " +
            "OR m.developer.developerId = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);

    /**
     * Finds distinct projects whose owner or any project member possesses the given skill.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.owner o " +
            "LEFT JOIN o.skills os " +
            "LEFT JOIN p.members m " +
            "LEFT JOIN m.developer md " +
            "LEFT JOIN md.skills ms " +
            "WHERE LOWER(os.name) = LOWER(:skillName) " +
            "OR LOWER(ms.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);
}
