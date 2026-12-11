package com.webdev2.tasktracker.runner;

import com.webdev2.tasktracker.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class EntityLifecycleRunner implements CommandLineRunner {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Transient state
        User user = new User("erika_dev", "original@example.com", LocalDateTime.now());

        // 2. Managed state
        entityManager.persist(user);
        entityManager.flush();

        // 3. Detached state
        entityManager.detach(user);

        // 4. Modify email while detached
        user.setEmail("modified_detached@example.com");

        // 5. Do NOT merge it back -> database retains "original@example.com"
        System.out.println("Lifecycle test complete for user: " + user.getUsername());
    }
}
