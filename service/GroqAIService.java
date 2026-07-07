package com.nutrimind.service;

import com.nutrimind.entity.MealLog;
import com.nutrimind.entity.MoodLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GroqAIService {

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.api.url:https://api.groq.com/openai/v1/chat/completions}")
    private String groqApiUrl;

    @Autowired
    private RestTemplate restTemplate;

    public String analyzeUserLogs(List<MealLog> meals, List<MoodLog> moods) {
        if (meals.isEmpty() && moods.isEmpty()) {
            return "Not enough data to analyze. Please log more meals and moods.";
        }

        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("Analyze the following user's meals and moods from the past week. ");
        promptBuilder.append("Identify any correlations between their diet and their mental state (e.g., 'When you eat X, your stress increases'). ");
        promptBuilder.append("Keep the response concise, encouraging, and under 100 words.\n\n");

        promptBuilder.append("Meals logged:\n");
        for (MealLog meal : meals) {
            promptBuilder.append("- ").append(meal.getMealType()).append(": ").append(meal.getDescription())
                         .append(" (").append(meal.getCalories()).append(" kcal)\n");
        }

        promptBuilder.append("\nMoods logged:\n");
        for (MoodLog mood : moods) {
            promptBuilder.append("- ").append(mood.getMoodType()).append(" (Intensity: ").append(mood.getIntensity()).append("/10)\n");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(groqApiKey);

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", promptBuilder.toString());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "llama-3.1-8b-instant");
        requestBody.put("messages", new Object[]{message});

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(groqApiUrl, entity, Map.class);
            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> messageContent = (Map<String, Object>) choices.get(0).get("message");
                    return (String) messageContent.get("content");
                }
            }
            return "Unable to parse AI response at this time.";
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            e.printStackTrace();
            return "Groq API Error: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error communicating with Groq AI service: " + e.getMessage();
        }
    }
}
