package com.webdev2.tasktracker.repository;
import com.webdev2.tasktracker.model.TaskItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskItemRepository extends JpaRepository<TaskItem, Long> {
    Page<TaskItem> findByProjectId(Long projectId, Pageable pageable);
    Page<TaskItem> findByStatusIgnoreCase(String status, Pageable pageable);
}