package com.webdev2.tasktracker.service;

import com.webdev2.tasktracker.dto.CreateTaskRequest;
import com.webdev2.tasktracker.dto.TaskItemDTO;
import com.webdev2.tasktracker.dto.TaskTransferRequest;
import com.webdev2.tasktracker.dto.TaskTransferResponse;
import com.webdev2.tasktracker.dto.UpdateTaskRequest;
import com.webdev2.tasktracker.exception.BadRequestException;
import com.webdev2.tasktracker.exception.ConflictException;
import com.webdev2.tasktracker.exception.ResourceNotFoundException;
import com.webdev2.tasktracker.model.Project;
import com.webdev2.tasktracker.model.Tag;
import com.webdev2.tasktracker.model.TaskItem;
import com.webdev2.tasktracker.model.TaskTransfer;
import com.webdev2.tasktracker.repository.ProjectRepository;
import com.webdev2.tasktracker.repository.TaskItemRepository;
import com.webdev2.tasktracker.repository.TaskTransferRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskItemRestService {

    private final TaskItemRepository taskItemRepository;
    private final ProjectRepository projectRepository;
    private final TaskTransferRepository taskTransferRepository;

    public TaskItemRestService(TaskItemRepository taskItemRepository,
                               ProjectRepository projectRepository,
                               TaskTransferRepository taskTransferRepository) {
        this.taskItemRepository = taskItemRepository;
        this.projectRepository = projectRepository;
        this.taskTransferRepository = taskTransferRepository;
    }

    public TaskItemDTO toDTO(TaskItem task) {
        Long projectId = (task.getProject() != null) ? task.getProject().getId() : null;
        String projectName = (task.getProject() != null) ? task.getProject().getProjectName() : null;
        List<String> tagLabels = task.getTags().stream().map(Tag::getLabel).sorted().collect(Collectors.toList());
        return new TaskItemDTO(task.getId(), task.getTitle(), task.getStatus(), projectId, projectName, tagLabels);
    }

    @Transactional(readOnly = true)
    public Page<TaskItemDTO> findAll(int page, int size, Long projectId, String status) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.ASC, "id"));
        Page<TaskItem> result = (projectId != null)
                ? taskItemRepository.findByProjectId(projectId, pageable)
                : (status != null && !status.isBlank())
                    ? taskItemRepository.findByStatusIgnoreCase(status.trim(), pageable)
                    : taskItemRepository.findAll(pageable);
        return result.map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public TaskItemDTO findById(Long id) {
        TaskItem task = taskItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return toDTO(task);
    }

    @Transactional
    public TaskItemDTO create(CreateTaskRequest request) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));

        TaskItem task = new TaskItem(request.getTitle().trim(), request.getStatus().trim().toUpperCase());
        task.setProject(project);
        return toDTO(taskItemRepository.save(task));
    }

    @Transactional
    public TaskItemDTO updateFull(Long id, UpdateTaskRequest request) {
        TaskItem existing = taskItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        if (request.getTitle() == null || request.getTitle().isBlank()
                || request.getStatus() == null || request.getStatus().isBlank()
                || request.getProjectId() == null) {
            throw new BadRequestException("Full update (PUT) requires title, status, and projectId");
        }

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));

        existing.setTitle(request.getTitle().trim());
        existing.setStatus(request.getStatus().trim().toUpperCase());
        existing.setProject(project);
        return toDTO(taskItemRepository.save(existing));
    }

    @Transactional
    public TaskItemDTO updatePartial(Long id, UpdateTaskRequest request) {
        TaskItem existing = taskItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            existing.setTitle(request.getTitle().trim());
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            existing.setStatus(request.getStatus().trim().toUpperCase());
        }
        if (request.getProjectId() != null) {
            Project project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
            existing.setProject(project);
        }
        return toDTO(taskItemRepository.save(existing));
    }

    @Transactional
    public void deleteById(Long id) {
        TaskItem existing = taskItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        taskItemRepository.delete(existing);
    }

    /**
     * Atomic Multi-Record Business Workflow:
     * 1. Locks source and destination projects in deterministic ID order (prevents deadlocks).
     * 2. Enforces invariants (task exists, target project differs, task is not DONE).
     * 3. Updates the TaskItem row (first write) and flushes to MySQL.
     * 4. Supports controlled post-write failure simulation to verify full transaction rollback.
     * 5. Inserts an immutable TaskTransfer audit row (second write) and commits atomically.
     */
    @Transactional
    public TaskTransferResponse transferTask(Long taskId, TaskTransferRequest request) {
        TaskItem task = taskItemRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        Long sourceProjectId = task.getProject().getId();
        Long targetProjectId = request.getTargetProjectId();

        if (sourceProjectId.equals(targetProjectId)) {
            throw new ConflictException("Task #" + taskId + " is already assigned to project #" + targetProjectId);
        }
        if ("DONE".equalsIgnoreCase(task.getStatus())) {
            throw new ConflictException("Completed (DONE) tasks cannot be transferred between projects");
        }

        // Lock projects in ascending ID order to avoid concurrent deadlock races
        Long firstLockId = Math.min(sourceProjectId, targetProjectId);
        Long secondLockId = Math.max(sourceProjectId, targetProjectId);
        Project firstLocked = projectRepository.findByIdForUpdate(firstLockId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + firstLockId));
        Project secondLocked = projectRepository.findByIdForUpdate(secondLockId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + secondLockId));

        Project sourceProject = sourceProjectId.equals(firstLockId) ? firstLocked : secondLocked;
        Project targetProject = targetProjectId.equals(firstLockId) ? firstLocked : secondLocked;

        // First Write: reassign task to target project and optionally mark IN_PROGRESS
        task.setProject(targetProject);
        if (request.isMarkInProgress()) {
            task.setStatus("IN_PROGRESS");
        }
        taskItemRepository.saveAndFlush(task);

        // Controlled post-write failure test hook (triggers Spring @Transactional rollback)
        if (request.isSimulateFailure()) {
            throw new IllegalStateException("Controlled post-write failure triggered after updating task #" + taskId);
        }

        // Second Write: record immutable audit transfer entry
        String cleanNote = (request.getNote() != null && !request.getNote().isBlank())
                ? request.getNote().trim()
                : "Transferred from " + sourceProject.getProjectName() + " to " + targetProject.getProjectName();

        TaskTransfer transfer = new TaskTransfer(task, sourceProject, targetProject, cleanNote);
        TaskTransfer savedTransfer = taskTransferRepository.saveAndFlush(transfer);

        return new TaskTransferResponse(
                savedTransfer.getId(),
                task.getId(),
                task.getTitle(),
                task.getStatus(),
                sourceProject.getId(),
                sourceProject.getProjectName(),
                targetProject.getId(),
                targetProject.getProjectName(),
                savedTransfer.getNote(),
                savedTransfer.getTransferredAt()
        );
    }
}