package com.nutrimind.service;

import com.nutrimind.dto.MealRequest;
import com.nutrimind.entity.MealLog;
import com.nutrimind.entity.User;
import com.nutrimind.repository.MealRepository;
import com.nutrimind.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MealService {

    @Autowired
    private MealRepository mealRepository;

    @Autowired
    private UserRepository userRepository;

    public MealLog logMeal(Long userId, MealRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        MealLog meal = new MealLog();
        meal.setUser(user);
        meal.setDescription(request.getDescription());
        meal.setCalories(request.getCalories());
        meal.setMealType(request.getMealType());

        return mealRepository.save(meal);
    }

    public List<MealLog> getMealsByUser(Long userId) {
        return mealRepository.findByUserIdOrderByLoggedAtDesc(userId);
    }

    public void deleteMeal(Long id) {
        mealRepository.deleteById(id);
    }
    
    public MealLog getMealById(Long id) {
        return mealRepository.findById(id).orElseThrow(() -> new RuntimeException("Meal not found"));
    }
}