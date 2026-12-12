package com.webdev2.tasktracker.service;

import com.webdev2.tasktracker.dto.CreateProjectRequest;
import com.webdev2.tasktracker.dto.ProjectDTO;
import com.webdev2.tasktracker.dto.UpdateProjectRequest;
import com.webdev2.tasktracker.model.Project;
import com.webdev2.tasktracker.model.User;
import com.webdev2.tasktracker.repository.ProjectRepository;
import com.webdev2.tasktracker.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProjectService {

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
    public List<ProjectDTO> findAll() {
        return projectRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public Optional<ProjectDTO> findById(Long id) {
        return projectRepository.findById(id).map(this::toDTO);
    }

    @Transactional
    public ProjectDTO create(CreateProjectRequest request) {
        if (request.getProjectName() == null || request.getProjectName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project name is required");
        }
        if (projectRepository.existsByProjectNameIgnoreCase(request.getProjectName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project name already exists: " + request.getProjectName());
        }
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found with id: " + request.getOwnerId()));

        Project project = new Project(request.getProjectName(), owner);
        Project saved = projectRepository.save(project);
        return toDTO(saved);
    }

    @Transactional
    public Optional<ProjectDTO> updateFull(Long id, UpdateProjectRequest request) {
        return projectRepository.findById(id).map(existing -> {
            if (request.getProjectName() == null || request.getProjectName().isBlank() || request.getOwnerId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Full update (PUT) requires both projectName and ownerId");
            }
            if (!existing.getProjectName().equalsIgnoreCase(request.getProjectName())
                    && projectRepository.existsByProjectNameIgnoreCase(request.getProjectName())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Project name already exists: " + request.getProjectName());
            }
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found with id: " + request.getOwnerId()));

            existing.setProjectName(request.getProjectName());
            existing.setOwner(owner);
            return toDTO(projectRepository.save(existing));
        });
    }

    @Transactional
    public Optional<ProjectDTO> updatePartial(Long id, UpdateProjectRequest request) {
        return projectRepository.findById(id).map(existing -> {
            if (request.getProjectName() != null && !request.getProjectName().isBlank()) {
                if (!existing.getProjectName().equalsIgnoreCase(request.getProjectName())
                        && projectRepository.existsByProjectNameIgnoreCase(request.getProjectName())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Project name already exists: " + request.getProjectName());
                }
                existing.setProjectName(request.getProjectName());
            }
            if (request.getOwnerId() != null) {
                User owner = userRepository.findById(request.getOwnerId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found with id: " + request.getOwnerId()));
                existing.setOwner(owner);
            }
            return toDTO(projectRepository.save(existing));
        });
    }

    @Transactional
    public boolean deleteById(Long id) {
        if (!projectRepository.existsById(id)) {
            return false;
        }
        projectRepository.deleteById(id);
        return true;
    }
}
