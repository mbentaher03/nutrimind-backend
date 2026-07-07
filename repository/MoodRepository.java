package com.nutrimind.repository;

import com.nutrimind.entity.MoodLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MoodRepository extends JpaRepository<MoodLog, Long> {
    List<MoodLog> findByUserIdOrderByLoggedAtDesc(Long userId);
}