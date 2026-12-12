package com.webdev2.tasktracker.dto;

public class ProjectDTO {
    private Long id;
    private String projectName;
    private Long ownerId;
    private int taskCount;

    public ProjectDTO() {}

    public ProjectDTO(Long id, String projectName, Long ownerId, int taskCount) {
        this.id = id;
        this.projectName = projectName;
        this.ownerId = ownerId;
        this.taskCount = taskCount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public int getTaskCount() { return taskCount; }
    public void setTaskCount(int taskCount) { this.taskCount = taskCount; }
}
