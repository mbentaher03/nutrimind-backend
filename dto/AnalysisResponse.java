package com.nutrimind.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AnalysisResponse {
    
    public AnalysisResponse() {}
    public AnalysisResponse(String insights) { this.insights = insights; }

    private String insights;

    public String getInsights() { return insights; }
    public void setInsights(String insights) { this.insights = insights; }
}
