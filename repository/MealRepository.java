package com.nutrimind.repository;

import com.nutrimind.entity.MealLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MealRepository extends JpaRepository<MealLog, Long> {
    List<MealLog> findByUserIdOrderByLoggedAtDesc(Long userId);
}