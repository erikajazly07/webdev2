package com.webdev2.tasktracker.service;

import com.webdev2.tasktracker.exception.TaskNotFoundException;
import com.webdev2.tasktracker.model.Task;
import com.webdev2.tasktracker.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task with ID " + id + " was not found."));
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }
}
