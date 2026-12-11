package com.webdev2.tasktracker.runner;

import com.webdev2.tasktracker.model.Pet;
import com.webdev2.tasktracker.repository.PetRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final PetRepository petRepository;

    public DataSeeder(PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    @Override
    public void run(String... args) {
        if (petRepository.count() == 0) {
            petRepository.save(new Pet("MC-1001", "Bantay", "Dog", "Aspin"));
            petRepository.save(new Pet("MC-1002", "Muning", "Cat", "Puspin"));
            petRepository.save(new Pet("MC-1003", "Max", "Dog", "Golden Retriever"));
        }
        System.out.println("Smoke test findAll() count: " + petRepository.findAll().size());
    }
}