package com.Saihitesh.ResumeAnalyzer.AiReport;

import com.Saihitesh.ResumeAnalyzer.ResumeFolder.Resume;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ai_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "resume_id", nullable = false)
    @JsonBackReference(value = "resume-report")
    private Resume resume;

    private String extractedName;

    @Column(columnDefinition = "TEXT")
    private String extractedSkills;

    @Column(columnDefinition = "TEXT")
    private String extractedExperience;

    @Column(columnDefinition = "TEXT")
    private String extractedEducation;

    @Column(columnDefinition = "TEXT")
    private String recommendedJobs;

    @ElementCollection
    @CollectionTable(
            name = "ai_report_job_links",
            joinColumns = @JoinColumn(name = "ai_report_id")
    )
    @Column(name = "job_link",columnDefinition = "LONGTEXT")
    private List<String> jobLinks = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String suggestedImprovements;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String analysisFeedback;

    private Double resumeScore;

    private LocalDateTime generatedAt;
}
