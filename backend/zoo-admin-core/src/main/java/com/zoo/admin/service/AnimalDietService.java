package com.zoo.admin.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zoo.admin.entity.AnimalDiet;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnimalDietService {

    private final JsonStorageService storageService;
    private static final String FILE_NAME = "animal_diets.json";

    public List<AnimalDiet> list() {
        return storageService.loadData(FILE_NAME, new TypeReference<List<AnimalDiet>>() {}, new ArrayList<>());
    }

    public List<AnimalDiet> listByAnimalId(String animalId) {
        return list().stream()
                .filter(d -> animalId.equals(d.getAnimalId()))
                .sorted(Comparator.comparing(AnimalDiet::getRecordDate).reversed())
                .collect(Collectors.toList());
    }

    public List<AnimalDiet> listByAnimalIdWithinDays(String animalId, int days) {
        LocalDate cutoffDate = LocalDate.now().minusDays(days);
        return list().stream()
                .filter(d -> animalId.equals(d.getAnimalId()))
                .filter(d -> d.getRecordDate() != null && !d.getRecordDate().isBefore(cutoffDate))
                .sorted(Comparator.comparing(AnimalDiet::getRecordDate).reversed())
                .collect(Collectors.toList());
    }

    public AnimalDiet getById(String id) {
        return list().stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public AnimalDiet create(AnimalDiet diet) {
        List<AnimalDiet> diets = list();
        diet.setId(UUID.randomUUID().toString());
        diet.setCreatedAt(LocalDateTime.now());
        diet.setUpdatedAt(LocalDateTime.now());
        diets.add(diet);
        storageService.saveData(FILE_NAME, diets);
        return diet;
    }

    public AnimalDiet update(AnimalDiet diet) {
        List<AnimalDiet> diets = list();
        for (int i = 0; i < diets.size(); i++) {
            if (diets.get(i).getId().equals(diet.getId())) {
                diet.setUpdatedAt(LocalDateTime.now());
                diets.set(i, diet);
                storageService.saveData(FILE_NAME, diets);
                return diet;
            }
        }
        return null;
    }

    public boolean delete(String id) {
        List<AnimalDiet> diets = list();
        boolean removed = diets.removeIf(d -> d.getId().equals(id));
        if (removed) {
            storageService.saveData(FILE_NAME, diets);
        }
        return removed;
    }
}
