package com.nutrimind.controller;

import com.nutrimind.dto.AnalysisResponse;
import com.nutrimind.entity.MealLog;
import com.nutrimind.entity.MoodLog;
import com.nutrimind.service.GroqAIService;
import com.nutrimind.service.MealService;
import com.nutrimind.service.MoodService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    @Autowired
    private GroqAIService groqAIService;

    @Autowired
    private MealService mealService;

    @Autowired
    private MoodService moodService;

    private Long getUserIdFromSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            throw new RuntimeException("Unauthorized access");
        }
        return (Long) session.getAttribute("userId");
    }

    @PostMapping("/ask")
    public ResponseEntity<?> analyzeWeek(HttpServletRequest httpRequest) {
        try {
            Long userId = getUserIdFromSession(httpRequest);
            
            // Get user's meals and moods
            List<MealLog> meals = mealService.getMealsByUser(userId);
            List<MoodLog> moods = moodService.getMoodsByUser(userId);
            
            // Generate insights using Groq AI
            String insights = groqAIService.analyzeUserLogs(meals, moods);
            
            return ResponseEntity.ok(new AnalysisResponse(insights));
            
        } catch (RuntimeException e) {
             if ("Unauthorized access".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
