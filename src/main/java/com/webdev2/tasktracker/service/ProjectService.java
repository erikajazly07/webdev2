package com.webdev2.tasktracker.service;

import com.webdev2.tasktracker.dto.CreateProjectRequest;
import com.webdev2.tasktracker.dto.ProjectDTO;
import com.webdev2.tasktracker.dto.UpdateProjectRequest;
import com.webdev2.tasktracker.exception.BadRequestException;
import com.webdev2.tasktracker.exception.ConflictException;
import com.webdev2.tasktracker.exception.ResourceNotFoundException;
import com.webdev2.tasktracker.model.Project;
import com.webdev2.tasktracker.model.User;
import com.webdev2.tasktracker.repository.ProjectRepository;
import com.webdev2.tasktracker.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ProjectService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public ProjectDTO toDTO(Project p) {
        Long ownerId = (p.getOwner() != null) ? p.getOwner().getId() : null;
        int taskCount = (p.getTasks() != null) ? p.getTasks().size() : 0;
        return new ProjectDTO(p.getId(), p.getProjectName(), ownerId, taskCount);
    }

    @Transactional
    public Page<ProjectDTO> findAll(int page, int size, String sortBy, String direction, String nameFilter, Long ownerIdFilter) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(sortDirection, sortBy));

        Page<Project> projectPage;
        if (nameFilter != null && !nameFilter.isBlank()) {
            projectPage = projectRepository.findByProjectNameContainingIgnoreCase(nameFilter.trim(), pageable);
        } else if (ownerIdFilter != null) {
            projectPage = projectRepository.findByOwnerId(ownerIdFilter, pageable);
        } else {
            projectPage = projectRepository.findAll(pageable);
        }

        return projectPage.map(this::toDTO);
    }

    @Transactional
    public ProjectDTO findById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        return toDTO(project);
    }

    @Transactional
    public ProjectDTO create(CreateProjectRequest request) {
        if (projectRepository.existsByProjectNameIgnoreCase(request.getProjectName())) {
            throw new ConflictException("Project name already exists: " + request.getProjectName());
        }
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + request.getOwnerId()));

        Project project = new Project(request.getProjectName(), owner);
        Project saved = projectRepository.save(project);
        return toDTO(saved);
    }

    @Transactional
    public ProjectDTO updateFull(Long id, UpdateProjectRequest request) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        if (request.getProjectName() == null || request.getProjectName().isBlank() || request.getOwnerId() == null) {
            throw new BadRequestException("Full update (PUT) requires both projectName and ownerId");
        }
        if (!existing.getProjectName().equalsIgnoreCase(request.getProjectName())
                && projectRepository.existsByProjectNameIgnoreCase(request.getProjectName())) {
            throw new ConflictException("Project name already exists: " + request.getProjectName());
        }
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + request.getOwnerId()));

        existing.setProjectName(request.getProjectName());
        existing.setOwner(owner);
        return toDTO(projectRepository.save(existing));
    }

    @Transactional
    public ProjectDTO updatePartial(Long id, UpdateProjectRequest request) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        if (request.getProjectName() != null && !request.getProjectName().isBlank()) {
            if (!existing.getProjectName().equalsIgnoreCase(request.getProjectName())
                    && projectRepository.existsByProjectNameIgnoreCase(request.getProjectName())) {
                throw new ConflictException("Project name already exists: " + request.getProjectName());
            }
            existing.setProjectName(request.getProjectName());
        }
        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + request.getOwnerId()));
            existing.setOwner(owner);
        }
        return toDTO(projectRepository.save(existing));
    }

    @Transactional
    public void deleteById(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }
}
