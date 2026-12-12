package com.webdev2.tasktracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tags")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String label;

    public Tag() {}
    public Tag(String label) { this.label = label; }

    public Long getId() { return id; }
    public String getLabel() { return label; }
}