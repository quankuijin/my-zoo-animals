package com.zoo.admin.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Animal {
    private String id;
    private String name;
    private String species;
    private String breed;
    private String age;
    private String gender;
    private String area;
    private String description;
    private String introduction;
    private String avatar;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
