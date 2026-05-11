package com.zoo.admin.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zoo.admin.entity.AnimalHabit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnimalHabitService {

    private final JsonStorageService storageService;
    private static final String FILE_NAME = "animal_habits.json";

    public List<AnimalHabit> list() {
        return storageService.loadData(FILE_NAME, new TypeReference<List<AnimalHabit>>() {}, new ArrayList<>());
    }

    public AnimalHabit getById(String id) {
        return list().stream()
                .filter(h -> h.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public AnimalHabit getByAnimalId(String animalId) {
        return list().stream()
                .filter(h -> animalId.equals(h.getAnimalId()))
                .findFirst()
                .orElse(null);
    }

    public AnimalHabit create(AnimalHabit habit) {
        List<AnimalHabit> habits = list();
        habit.setId(UUID.randomUUID().toString());
        habit.setCreatedAt(LocalDateTime.now());
        habit.setUpdatedAt(LocalDateTime.now());
        habits.add(habit);
        storageService.saveData(FILE_NAME, habits);
        return habit;
    }

    public AnimalHabit update(AnimalHabit habit) {
        List<AnimalHabit> habits = list();
        for (int i = 0; i < habits.size(); i++) {
            if (habits.get(i).getId().equals(habit.getId())) {
                habit.setUpdatedAt(LocalDateTime.now());
                habits.set(i, habit);
                storageService.saveData(FILE_NAME, habits);
                return habit;
            }
        }
        return null;
    }

    public AnimalHabit saveByAnimalId(AnimalHabit habit) {
        AnimalHabit existing = getByAnimalId(habit.getAnimalId());
        if (existing != null) {
            habit.setId(existing.getId());
            return update(habit);
        } else {
            return create(habit);
        }
    }

    public boolean delete(String id) {
        List<AnimalHabit> habits = list();
        boolean removed = habits.removeIf(h -> h.getId().equals(id));
        if (removed) {
            storageService.saveData(FILE_NAME, habits);
        }
        return removed;
    }
}
