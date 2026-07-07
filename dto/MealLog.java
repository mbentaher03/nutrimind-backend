package com.nutrimind.dto;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.nutrimind.entity.User;

@Entity
@Table(name = "meal_logs")
public class MealLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    private Integer calories;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false)
    private MealType mealType;

    @Column(name = "logged_at")
    private LocalDateTime loggedAt;

    @PrePersist
    protected void onCreate() {
        this.loggedAt = LocalDateTime.now();
    }

    public enum MealType {
        BREAKFAST, LUNCH, DINNER, SNACK
    }

    // Getters
    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getDescription() { return description; }
    public Integer getCalories() { return calories; }
    public MealType getMealType() { return mealType; }
    public LocalDateTime getLoggedAt() { return loggedAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setUser(User user) { this.user = user; }
    public void setDescription(String description) { this.description = description; }
    public void setCalories(Integer calories) { this.calories = calories; }
    public void setMealType(MealType mealType) { this.mealType = mealType; }
    public void setLoggedAt(LocalDateTime loggedAt) { this.loggedAt = loggedAt; }
}