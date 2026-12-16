package com.webdev2.tasktracker.dto;
import java.util.List;

public class TaskItemDTO {
    private Long id;
    private String title;
    private String status;
    private Long projectId;
    private String projectName;
    private List<String> tags;

    public TaskItemDTO() {}
    public TaskItemDTO(Long id, String title, String status, Long projectId, String projectName, List<String> tags) {
        this.id = id; this.title = title; this.status = status;
        this.projectId = projectId; this.projectName = projectName; this.tags = tags;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
    public Long getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public List<String> getTags() { return tags; }
}