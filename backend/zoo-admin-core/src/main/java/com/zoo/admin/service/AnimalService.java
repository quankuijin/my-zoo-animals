package com.zoo.admin.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zoo.admin.entity.Animal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnimalService {

    private final JsonStorageService storageService;
    private static final String FILE_NAME = "animals.json";

    public List<Animal> list() {
        return storageService.loadData(FILE_NAME, new TypeReference<List<Animal>>() {}, new ArrayList<>());
    }

    public Animal getById(String id) {
        return list().stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Animal create(Animal animal) {
        List<Animal> animals = list();
        animal.setId(UUID.randomUUID().toString());
        animal.setCreatedAt(LocalDateTime.now());
        animal.setUpdatedAt(LocalDateTime.now());
        animals.add(animal);
        storageService.saveData(FILE_NAME, animals);
        return animal;
    }

    public Animal update(Animal animal) {
        List<Animal> animals = list();
        for (int i = 0; i < animals.size(); i++) {
            if (animals.get(i).getId().equals(animal.getId())) {
                animal.setUpdatedAt(LocalDateTime.now());
                animals.set(i, animal);
                storageService.saveData(FILE_NAME, animals);
                return animal;
            }
        }
        return null;
    }

    public boolean delete(String id) {
        List<Animal> animals = list();
        boolean removed = animals.removeIf(a -> a.getId().equals(id));
        if (removed) {
            storageService.saveData(FILE_NAME, animals);
        }
        return removed;
    }
}
