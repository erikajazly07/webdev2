package com.webdev2.tasktracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "task_transfers")
public class TaskTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private TaskItem task;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_project_id", nullable = false)
    private Project fromProject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_project_id", nullable = false)
    private Project toProject;

    @Column(length = 255)
    private String note;

    @Column(name = "transferred_at", nullable = false)
    private LocalDateTime transferredAt = LocalDateTime.now();

    public TaskTransfer() {}

    public TaskTransfer(TaskItem task, Project fromProject, Project toProject, String note) {
        this.task = task;
        this.fromProject = fromProject;
        this.toProject = toProject;
        this.note = note;
        this.transferredAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public TaskItem getTask() { return task; }
    public Project getFromProject() { return fromProject; }
    public Project getToProject() { return toProject; }
    public String getNote() { return note; }
    public LocalDateTime getTransferredAt() { return transferredAt; }
}