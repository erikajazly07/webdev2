package com.webdev2.tasktracker.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateProjectRequest {

    @NotBlank(message = "Project name must not be blank")
    @Size(min = 3, max = 100, message = "Project name must be between 3 and 100 characters")
    private String projectName;

    @NotNull(message = "Owner ID is required")
    @Min(value = 1, message = "Owner ID must be at least 1")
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
