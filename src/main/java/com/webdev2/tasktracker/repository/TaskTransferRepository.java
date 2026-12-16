package com.webdev2.tasktracker.repository;

import com.webdev2.tasktracker.model.TaskTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskTransferRepository extends JpaRepository<TaskTransfer, Long> {
    List<TaskTransfer> findByTaskIdOrderByTransferredAtDesc(Long taskId);
}