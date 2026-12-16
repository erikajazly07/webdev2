package com.webdev2.tasktracker.service;
import com.webdev2.tasktracker.dto.TaskItemDTO;
import com.webdev2.tasktracker.exception.ResourceNotFoundException;
import com.webdev2.tasktracker.model.Tag;
import com.webdev2.tasktracker.model.TaskItem;
import com.webdev2.tasktracker.repository.TaskItemRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskItemRestService {
    private final TaskItemRepository taskItemRepository;
    public TaskItemRestService(TaskItemRepository taskItemRepository) { this.taskItemRepository = taskItemRepository; }

    public TaskItemDTO toDTO(TaskItem task) {
        Long projectId = (task.getProject() != null) ? task.getProject().getId() : null;
        String projectName = (task.getProject() != null) ? task.getProject().getProjectName() : null;
        List<String> tagLabels = task.getTags().stream().map(Tag::getLabel).sorted().collect(Collectors.toList());
        return new TaskItemDTO(task.getId(), task.getTitle(), task.getStatus(), projectId, projectName, tagLabels);
    }

    @Transactional
    public Page<TaskItemDTO> findAll(int page, int size, Long projectId, String status) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.ASC, "id"));
        Page<TaskItem> result = (projectId != null)
                ? taskItemRepository.findByProjectId(projectId, pageable)
                : (status != null && !status.isBlank())
                    ? taskItemRepository.findByStatusIgnoreCase(status.trim(), pageable)
                    : taskItemRepository.findAll(pageable);
        return result.map(this::toDTO);
    }

    @Transactional
    public TaskItemDTO findById(Long id) {
        TaskItem task = taskItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return toDTO(task);
    }
}