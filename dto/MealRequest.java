package com.nutrimind.dto;

import com.nutrimind.entity.MealLog.MealType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class MealRequest {

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Calories are required")
    @Min(value = 0, message = "Calories must be positive")
    private Integer calories;

    @NotNull(message = "Meal type is required")
    private MealType mealType;

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getCalories() { return calories; }
    public void setCalories(Integer calories) { this.calories = calories; }

    public MealType getMealType() { return mealType; }
    public void setMealType(MealType mealType) { this.mealType = mealType; }
}
