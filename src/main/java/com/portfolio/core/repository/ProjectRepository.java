package com.portfolio.core.repository;

import com.portfolio.core.model.Project;
import com.portfolio.core.model.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    Page<Project> findByStatus(ProjectStatus status, Pageable pageable);

    Page<Project> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Project> findByStatusAndNameContainingIgnoreCase(ProjectStatus status, String name, Pageable pageable);

}
