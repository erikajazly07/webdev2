package com.webdev2.tasktracker.repository;

import com.webdev2.tasktracker.model.Task;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TaskRepository {

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public List<Task> findAll() {
        return new ArrayList<>(tasks);
    }

    public Optional<Task> findById(Long id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst();
    }

    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(idCounter.getAndIncrement());
            tasks.add(task);
        } else {
            findById(task.getId()).ifPresentOrElse(
                    existing -> {
                        existing.setTitle(task.getTitle());
                        existing.setDescription(task.getDescription());
                        existing.setCompleted(task.isCompleted());
                    },
                    () -> tasks.add(task)
            );
        }
        return task;
    }
}
