package com.webdev2.tasktracker.runner;
import com.webdev2.tasktracker.repository.ProjectRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final ProjectRepository projectRepository;
    public DataSeeder(ProjectRepository projectRepository) { this.projectRepository = projectRepository; }
    @Override
    public void run(String... args) {
        System.out.println("Connected to MySQL task_tracker_w13. Seeded projects count: " + projectRepository.count());
    }
}