package com.zoo.admin.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zoo.admin.entity.AnimalHealthRecord;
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
public class AnimalHealthRecordService {

    private final JsonStorageService storageService;
    private static final String FILE_NAME = "animal_health_records.json";

    public List<AnimalHealthRecord> list() {
        return storageService.loadData(FILE_NAME, new TypeReference<List<AnimalHealthRecord>>() {}, new ArrayList<>());
    }

    public List<AnimalHealthRecord> listByAnimalId(String animalId) {
        return list().stream()
                .filter(r -> animalId.equals(r.getAnimalId()))
                .sorted(Comparator.comparing(AnimalHealthRecord::getRecordDate).reversed())
                .collect(Collectors.toList());
    }

    public List<AnimalHealthRecord> listByAnimalIdWithinDays(String animalId, int days) {
        LocalDate cutoffDate = LocalDate.now().minusDays(days);
        return list().stream()
                .filter(r -> animalId.equals(r.getAnimalId()))
                .filter(r -> r.getRecordDate() != null && !r.getRecordDate().isBefore(cutoffDate))
                .sorted(Comparator.comparing(AnimalHealthRecord::getRecordDate).reversed())
                .collect(Collectors.toList());
    }

    public AnimalHealthRecord getById(String id) {
        return list().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public AnimalHealthRecord create(AnimalHealthRecord record) {
        List<AnimalHealthRecord> records = list();
        record.setId(UUID.randomUUID().toString());
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        records.add(record);
        storageService.saveData(FILE_NAME, records);
        return record;
    }

    public AnimalHealthRecord update(AnimalHealthRecord record) {
        List<AnimalHealthRecord> records = list();
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getId().equals(record.getId())) {
                record.setUpdatedAt(LocalDateTime.now());
                records.set(i, record);
                storageService.saveData(FILE_NAME, records);
                return record;
            }
        }
        return null;
    }

    public boolean delete(String id) {
        List<AnimalHealthRecord> records = list();
        boolean removed = records.removeIf(r -> r.getId().equals(id));
        if (removed) {
            storageService.saveData(FILE_NAME, records);
        }
        return removed;
    }
}
