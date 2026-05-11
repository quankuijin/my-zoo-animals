package com.zoo.admin.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnimalDiet {
    private String id;
    private String animalId;
    private LocalDate recordDate;
    private String foodType;
    private String foodAmount;
    private String waterAmount;
    private String feedingFrequency;
    private String dietaryRestrictions;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
