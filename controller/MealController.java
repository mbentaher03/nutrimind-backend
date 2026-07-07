package com.nutrimind.controller;

import com.nutrimind.dto.MealRequest;
import com.nutrimind.entity.MealLog;
import com.nutrimind.service.MealService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meals")
public class MealController {

    @Autowired
    private MealService mealService;

    private Long getUserIdFromSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            throw new RuntimeException("Unauthorized access");
        }
        return (Long) session.getAttribute("userId");
    }

    @PostMapping
    public ResponseEntity<?> logMeal(@Valid @RequestBody MealRequest request, BindingResult result, HttpServletRequest httpRequest) {
        if (result.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : result.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            return ResponseEntity.badRequest().body(errors);
        }

        try {
            Long userId = getUserIdFromSession(httpRequest);
            MealLog savedMeal = mealService.logMeal(userId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMeal);
        } catch (RuntimeException e) {
            if ("Unauthorized access".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllMeals(HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromSession(httpRequest);
            List<MealLog> meals = mealService.getMealsByUser(userId);
            return ResponseEntity.ok(meals);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMealById(@PathVariable Long id, HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromSession(httpRequest);
            MealLog meal = mealService.getMealById(id);
            if (!meal.getUser().getId().equals(userId)) {
                 return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied"));
            }
            return ResponseEntity.ok(meal);
        } catch (RuntimeException e) {
            if ("Unauthorized access".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMeal(@PathVariable Long id, HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromSession(httpRequest);
            MealLog meal = mealService.getMealById(id);
            if (!meal.getUser().getId().equals(userId)) {
                 return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied"));
            }
            mealService.deleteMeal(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            if ("Unauthorized access".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.notFound().build();
        }
    }
}