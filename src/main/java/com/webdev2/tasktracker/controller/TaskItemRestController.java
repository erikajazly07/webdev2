package com.webdev2.tasktracker.controller;
import com.webdev2.tasktracker.dto.TaskItemDTO;
import com.webdev2.tasktracker.service.TaskItemRestService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskItemRestController {
    private final TaskItemRestService taskItemRestService;
    public TaskItemRestController(TaskItemRestService taskItemRestService) { this.taskItemRestService = taskItemRestService; }

    @GetMapping
    public Page<TaskItemDTO> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String status) {
        return taskItemRestService.findAll(page, size, projectId, status);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskItemDTO> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskItemRestService.findById(id));
    }
}