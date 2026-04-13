package com.Saihitesh.ResumeAnalyzer.AiReport;

import com.Saihitesh.ResumeAnalyzer.ResumeFolder.Resume;
import com.Saihitesh.ResumeAnalyzer.ResumeFolder.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.apache.tika.exception.TikaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/ai-reports")
@RequiredArgsConstructor
public class AIReportController {

    private final AIReportService aiReportService;
    private final ResumeRepository resumeRepository;

    @PostMapping("/analyze/{resumeId}")
    public ResponseEntity<AIReport> analyzeResume(@PathVariable Long resumeId)
            throws IOException, TikaException {

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resume not found with id: " + resumeId)
                );

        AIReport report = aiReportService.generateAIReport(resume);
        return ResponseEntity.status(HttpStatus.CREATED).body(report);
    }

    @GetMapping("/resume/{resumeId}")
    public ResponseEntity<AIReport> getReportByResume(@PathVariable Long resumeId) {

        return aiReportService.getExistingReport(resumeId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getReportsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(
                aiReportService.getReportsByUser(userId)
        );
    }
}
