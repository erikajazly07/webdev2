package com.webdev2.tasktracker.controller;

import com.webdev2.tasktracker.dto.CreateTaskRequest;
import com.webdev2.tasktracker.dto.TaskItemDTO;
import com.webdev2.tasktracker.dto.TaskTransferRequest;
import com.webdev2.tasktracker.dto.TaskTransferResponse;
import com.webdev2.tasktracker.dto.UpdateTaskRequest;
import com.webdev2.tasktracker.service.TaskItemRestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/tasks")
public class TaskItemRestController {

    private final TaskItemRestService taskItemRestService;

    public TaskItemRestController(TaskItemRestService taskItemRestService) {
        this.taskItemRestService = taskItemRestService;
    }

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

    @PostMapping
    public ResponseEntity<TaskItemDTO> createTask(@Valid @RequestBody CreateTaskRequest request) {
        TaskItemDTO created = taskItemRestService.create(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskItemDTO> updateTaskFull(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequest request) {
        return ResponseEntity.ok(taskItemRestService.updateFull(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TaskItemDTO> updateTaskPartial(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequest request) {
        return ResponseEntity.ok(taskItemRestService.updatePartial(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskItemRestService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/transfer")
    public ResponseEntity<TaskTransferResponse> transferTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskTransferRequest request) {
        return ResponseEntity.ok(taskItemRestService.transferTask(id, request));
    }
}