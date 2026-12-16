package com.webdev2.tasktracker.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TaskTransferRequest {

    @NotNull(message = "Target projectId is required")
    private Long targetProjectId;

    @Size(max = 255, message = "Transfer note cannot exceed 255 characters")
    private String note;

    private boolean markInProgress = true;

    private boolean simulateFailure = false;

    public Long getTargetProjectId() { return targetProjectId; }
    public void setTargetProjectId(Long targetProjectId) { this.targetProjectId = targetProjectId; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public boolean isMarkInProgress() { return markInProgress; }
    public void setMarkInProgress(boolean markInProgress) { this.markInProgress = markInProgress; }
    public boolean isSimulateFailure() { return simulateFailure; }
    public void setSimulateFailure(boolean simulateFailure) { this.simulateFailure = simulateFailure; }
}