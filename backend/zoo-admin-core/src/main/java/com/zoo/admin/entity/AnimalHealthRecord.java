package com.zoo.admin.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnimalHealthRecord {
    private String id;
    private String animalId;
    private LocalDate recordDate;
    private String healthStatus;
    private String symptoms;
    private String treatment;
    private String veterinarian;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
