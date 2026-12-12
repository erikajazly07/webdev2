package com.webdev2.tasktracker.dto;

public class CreateProjectRequest {
    private String projectName;
    private Long ownerId;

    public CreateProjectRequest() {}

    public CreateProjectRequest(String projectName, Long ownerId) {
        this.projectName = projectName;
        this.ownerId = ownerId;
    }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
}
