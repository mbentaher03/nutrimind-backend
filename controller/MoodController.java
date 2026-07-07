package com.nutrimind.controller;

import com.nutrimind.dto.MoodRequest;
import com.nutrimind.entity.MoodLog;
import com.nutrimind.service.MoodService;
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
@RequestMapping("/api/moods")
public class MoodController {

    @Autowired
    private MoodService moodService;

    private Long getUserIdFromSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            throw new RuntimeException("Unauthorized access");
        }
        return (Long) session.getAttribute("userId");
    }

    @PostMapping
    public ResponseEntity<?> logMood(@Valid @RequestBody MoodRequest request, BindingResult result, HttpServletRequest httpRequest) {
        if (result.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : result.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            return ResponseEntity.badRequest().body(errors);
        }

        try {
            Long userId = getUserIdFromSession(httpRequest);
            MoodLog savedMood = moodService.logMood(userId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMood);
        } catch (RuntimeException e) {
            if ("Unauthorized access".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllMoods(HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromSession(httpRequest);
            List<MoodLog> moods = moodService.getMoodsByUser(userId);
            return ResponseEntity.ok(moods);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMood(@PathVariable Long id, HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromSession(httpRequest);
            // In a real app we should verify the mood belongs to the user first
            moodService.deleteMood(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            if ("Unauthorized access".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.notFound().build();
        }
    }
}