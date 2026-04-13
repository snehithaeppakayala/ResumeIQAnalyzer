package com.Saihitesh.ResumeAnalyzer.AiReport;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AIResponseDTO {

    private String extractedName;

    /**
     * Comma-separated skills extracted from resume
     * Example: "Java, Spring Boot, Hibernate, AWS"
     */
    private List<String> extractedSkills;

    private String extractedExperience;

    private String extractedEducation;

    /**
     * Job roles suggested by AI
     * Example: "Backend Developer, Java Developer"
     */
    private String recommendedJobs;

    /**
     * Resume score between 0 and 100
     */
    private Double resumeScore;

    private String summary;

    private String analysisFeedback;
}
