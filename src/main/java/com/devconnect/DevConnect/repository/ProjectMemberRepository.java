package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for {@link ProjectMember} join records.
 */
@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    List<ProjectMember> findByProjectProjectId(Long projectId);

    List<ProjectMember> findByDeveloperDeveloperId(Long developerId);

    boolean existsByProjectProjectIdAndDeveloperDeveloperId(Long projectId, Long developerId);
}
