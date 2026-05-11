package com.zoo.admin.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnimalHabit {
    private String id;
    private String animalId;
    private String activityPattern;
    private String socialBehavior;
    private String preferredEnvironment;
    private String sleepingHabits;
    private String specialNeeds;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
