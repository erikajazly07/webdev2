package com.webdev2.tasktracker.repository;

import com.webdev2.tasktracker.model.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByProjectNameIgnoreCase(String projectName);
    Page<Project> findByProjectNameContainingIgnoreCase(String projectName, Pageable pageable);
    Page<Project> findByOwnerId(Long ownerId, Pageable pageable);
}
