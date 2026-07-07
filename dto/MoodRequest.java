package com.nutrimind.dto;

import com.nutrimind.entity.MoodLog.MoodType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class MoodRequest {

    @NotNull(message = "Mood type is required")
    private MoodType moodType;

    private String notes;

    @NotNull(message = "Intensity is required")
    @Min(value = 1, message = "Intensity must be at least 1")
    @Max(value = 10, message = "Intensity must be at most 10")
    private Integer intensity;

    public MoodType getMoodType() { return moodType; }
    public void setMoodType(MoodType moodType) { this.moodType = moodType; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Integer getIntensity() { return intensity; }
    public void setIntensity(Integer intensity) { this.intensity = intensity; }
}