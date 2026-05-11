package com.zoo.admin.controller;

import com.zoo.admin.entity.*;
import com.zoo.admin.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/animals")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AnimalController {

    private final AnimalService animalService;
    private final AnimalHealthRecordService healthRecordService;
    private final AnimalHabitService habitService;
    private final AnimalDietService dietService;
    private final UserService userService;
    private final RoleService roleService;
    private final PermissionService permissionService;

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_KEEPER = "KEEPER";
    private static final String ROLE_TOUR_GUIDER = "TOUR_GUIDER";

    private boolean hasRole(String userId, String roleCode) {
        User user = userService.getById(userId);
        if (user == null || user.getRoleIds() == null) {
            return false;
        }
        for (String roleId : user.getRoleIds()) {
            Role role = roleService.getById(roleId);
            if (role != null && roleCode.equals(role.getCode())) {
                return true;
            }
        }
        return false;
    }

    private boolean isAdmin(String userId) {
        return hasRole(userId, ROLE_ADMIN);
    }

    private boolean isKeeper(String userId) {
        return hasRole(userId, ROLE_KEEPER);
    }

    private boolean isTourGuider(String userId) {
        return hasRole(userId, ROLE_TOUR_GUIDER);
    }

    private ResponseEntity<Map<String, Object>> forbiddenResponse(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        return ResponseEntity.status(403).body(result);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        Map<String, Object> result = new HashMap<>();
        List<Animal> allAnimals = animalService.list();
        
        int total = allAnimals.size();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<Animal> pageData = allAnimals.subList(Math.max(0, start), Math.max(0, end));

        result.put("success", true);
        result.put("data", pageData);
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("total", total);
        result.put("totalPages", totalPages);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable String id, HttpServletRequest request) {
        Animal animal = animalService.getById(id);
        Map<String, Object> result = new HashMap<>();
        if (animal != null) {
            result.put("success", true);
            result.put("data", animal);
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            result.put("message", "动物不存在");
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Animal animal, HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        if (!isAdmin(userId)) {
            return forbiddenResponse("只有管理员可以新增动物");
        }
        
        Map<String, Object> result = new HashMap<>();
        Animal created = animalService.create(animal);
        result.put("success", true);
        result.put("data", created);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable String id, 
            @RequestBody Animal animal, 
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        Animal existing = animalService.getById(id);
        if (existing == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "动物不存在");
            return ResponseEntity.notFound().build();
        }
        
        if (isAdmin(userId)) {
            animal.setId(id);
            Map<String, Object> result = new HashMap<>();
            Animal updated = animalService.update(animal);
            if (updated != null) {
                result.put("success", true);
                result.put("data", updated);
                return ResponseEntity.ok(result);
            }
            result.put("success", false);
            result.put("message", "更新失败");
            return ResponseEntity.badRequest().body(result);
        }
        
        return forbiddenResponse("只有管理员可以修改动物基本信息和区域");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable String id, HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        if (!isAdmin(userId)) {
            return forbiddenResponse("只有管理员可以删除动物");
        }
        
        Map<String, Object> result = new HashMap<>();
        boolean deleted = animalService.delete(id);
        if (deleted) {
            result.put("success", true);
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            result.put("message", "动物不存在");
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{animalId}/habits")
    public ResponseEntity<Map<String, Object>> getHabit(@PathVariable String animalId, HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        Map<String, Object> result = new HashMap<>();
        AnimalHabit habit = habitService.getByAnimalId(animalId);
        result.put("success", true);
        result.put("data", habit);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{animalId}/habits")
    public ResponseEntity<Map<String, Object>> saveHabit(
            @PathVariable String animalId, 
            @RequestBody AnimalHabit habit, 
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        if (!isKeeper(userId)) {
            return forbiddenResponse("只有饲养员可以维护生活习性信息");
        }
        
        habit.setAnimalId(animalId);
        Map<String, Object> result = new HashMap<>();
        AnimalHabit saved = habitService.saveByAnimalId(habit);
        result.put("success", true);
        result.put("data", saved);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{animalId}/health-records")
    public ResponseEntity<Map<String, Object>> getHealthRecords(
            @PathVariable String animalId,
            @RequestParam(required = false) Integer days,
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        Map<String, Object> result = new HashMap<>();
        List<AnimalHealthRecord> records;
        
        if (isTourGuider(userId)) {
            records = healthRecordService.listByAnimalIdWithinDays(animalId, 7);
        } else if (days != null) {
            records = healthRecordService.listByAnimalIdWithinDays(animalId, days);
        } else {
            records = healthRecordService.listByAnimalId(animalId);
        }
        
        result.put("success", true);
        result.put("data", records);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{animalId}/health-records")
    public ResponseEntity<Map<String, Object>> createHealthRecord(
            @PathVariable String animalId, 
            @RequestBody AnimalHealthRecord record, 
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        if (!isKeeper(userId)) {
            return forbiddenResponse("只有饲养员可以维护健康记录");
        }
        
        record.setAnimalId(animalId);
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDate.now());
        }
        Map<String, Object> result = new HashMap<>();
        AnimalHealthRecord created = healthRecordService.create(record);
        result.put("success", true);
        result.put("data", created);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/health-records/{id}")
    public ResponseEntity<Map<String, Object>> updateHealthRecord(
            @PathVariable String id, 
            @RequestBody AnimalHealthRecord record, 
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        if (!isKeeper(userId)) {
            return forbiddenResponse("只有饲养员可以修改健康记录");
        }
        
        record.setId(id);
        Map<String, Object> result = new HashMap<>();
        AnimalHealthRecord updated = healthRecordService.update(record);
        if (updated != null) {
            result.put("success", true);
            result.put("data", updated);
            return ResponseEntity.ok(result);
        }
        result.put("success", false);
        result.put("message", "记录不存在");
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/health-records/{id}")
    public ResponseEntity<Map<String, Object>> deleteHealthRecord(
            @PathVariable String id, 
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        if (!isKeeper(userId)) {
            return forbiddenResponse("只有饲养员可以删除健康记录");
        }
        
        Map<String, Object> result = new HashMap<>();
        boolean deleted = healthRecordService.delete(id);
        if (deleted) {
            result.put("success", true);
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            result.put("message", "记录不存在");
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{animalId}/diets")
    public ResponseEntity<Map<String, Object>> getDiets(
            @PathVariable String animalId,
            @RequestParam(required = false) Integer days,
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        Map<String, Object> result = new HashMap<>();
        List<AnimalDiet> diets;
        
        if (isTourGuider(userId)) {
            diets = dietService.listByAnimalIdWithinDays(animalId, 7);
        } else if (days != null) {
            diets = dietService.listByAnimalIdWithinDays(animalId, days);
        } else {
            diets = dietService.listByAnimalId(animalId);
        }
        
        result.put("success", true);
        result.put("data", diets);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{animalId}/diets")
    public ResponseEntity<Map<String, Object>> createDiet(
            @PathVariable String animalId, 
            @RequestBody AnimalDiet diet, 
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        if (!isKeeper(userId)) {
            return forbiddenResponse("只有饲养员可以维护饮食记录");
        }
        
        diet.setAnimalId(animalId);
        if (diet.getRecordDate() == null) {
            diet.setRecordDate(LocalDate.now());
        }
        Map<String, Object> result = new HashMap<>();
        AnimalDiet created = dietService.create(diet);
        result.put("success", true);
        result.put("data", created);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/diets/{id}")
    public ResponseEntity<Map<String, Object>> updateDiet(
            @PathVariable String id, 
            @RequestBody AnimalDiet diet, 
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        if (!isKeeper(userId)) {
            return forbiddenResponse("只有饲养员可以修改饮食记录");
        }
        
        diet.setId(id);
        Map<String, Object> result = new HashMap<>();
        AnimalDiet updated = dietService.update(diet);
        if (updated != null) {
            result.put("success", true);
            result.put("data", updated);
            return ResponseEntity.ok(result);
        }
        result.put("success", false);
        result.put("message", "记录不存在");
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/diets/{id}")
    public ResponseEntity<Map<String, Object>> deleteDiet(
            @PathVariable String id, 
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        if (!isKeeper(userId)) {
            return forbiddenResponse("只有饲养员可以删除饮食记录");
        }
        
        Map<String, Object> result = new HashMap<>();
        boolean deleted = dietService.delete(id);
        if (deleted) {
            result.put("success", true);
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            result.put("message", "记录不存在");
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{animalId}/detail")
    public ResponseEntity<Map<String, Object>> getAnimalDetail(
            @PathVariable String animalId,
            HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        
        Map<String, Object> result = new HashMap<>();
        Animal animal = animalService.getById(animalId);
        if (animal == null) {
            result.put("success", false);
            result.put("message", "动物不存在");
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Object> detail = new HashMap<>();
        detail.put("animal", animal);
        detail.put("habit", habitService.getByAnimalId(animalId));
        
        if (isTourGuider(userId)) {
            detail.put("healthRecords", healthRecordService.listByAnimalIdWithinDays(animalId, 7));
            detail.put("diets", dietService.listByAnimalIdWithinDays(animalId, 7));
        } else {
            detail.put("healthRecords", healthRecordService.listByAnimalId(animalId));
            detail.put("diets", dietService.listByAnimalId(animalId));
        }
        
        result.put("success", true);
        result.put("data", detail);
        return ResponseEntity.ok(result);
    }
}
