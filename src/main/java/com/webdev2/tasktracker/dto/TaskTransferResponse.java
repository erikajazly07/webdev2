package com.webdev2.tasktracker.dto;

import java.time.LocalDateTime;

public class TaskTransferResponse {
    private Long transferId;
    private Long taskId;
    private String taskTitle;
    private String taskStatus;
    private Long fromProjectId;
    private String fromProjectName;
    private Long toProjectId;
    private String toProjectName;
    private String note;
    private LocalDateTime transferredAt;

    public TaskTransferResponse(Long transferId, Long taskId, String taskTitle, String taskStatus,
                                Long fromProjectId, String fromProjectName, Long toProjectId,
                                String toProjectName, String note, LocalDateTime transferredAt) {
        this.transferId = transferId;
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.taskStatus = taskStatus;
        this.fromProjectId = fromProjectId;
        this.fromProjectName = fromProjectName;
        this.toProjectId = toProjectId;
        this.toProjectName = toProjectName;
        this.note = note;
        this.transferredAt = transferredAt;
    }

    public Long getTransferId() { return transferId; }
    public Long getTaskId() { return taskId; }
    public String getTaskTitle() { return taskTitle; }
    public String getTaskStatus() { return taskStatus; }
    public Long getFromProjectId() { return fromProjectId; }
    public String getFromProjectName() { return fromProjectName; }
    public Long getToProjectId() { return toProjectId; }
    public String getToProjectName() { return toProjectName; }
    public String getNote() { return note; }
    public LocalDateTime getTransferredAt() { return transferredAt; }
}