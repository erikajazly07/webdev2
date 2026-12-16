package com.webdev2.tasktracker.dto;

public class UserOptionDTO {
    private Long id;
    private String username;
    private String email;

    public UserOptionDTO(Long id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
}