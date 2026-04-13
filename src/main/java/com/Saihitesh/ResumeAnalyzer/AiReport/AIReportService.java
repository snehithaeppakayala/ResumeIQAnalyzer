package com.Saihitesh.ResumeAnalyzer.AiReport;

import com.Saihitesh.ResumeAnalyzer.ResumeFolder.Resume;
import com.Saihitesh.ResumeAnalyzer.ResumeFolder.ResumeRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AIReportService {

    private final ResumeRepository resumeRepository;
    private final AIReportRepository aiReportRepository;
    private final OpenAiService openAiService;
    private final WebClient webClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${rapidapi.key}")
    private String rapidApiKey;

    @Value("${rapidapi.host}")
    private String rapidApiHost;

    public AIReport generateAIReport(Resume resume) throws IOException, TikaException {

        String resumeText = extractTextFromResume(resume.getFilePath());

        AIResponseDTO dto = analyzeWithGPT(resumeText);

        List<String> jobLinks = fetchRealTimeJobs(dto.getExtractedSkills());

        AIReport report = mapToEntity(dto, resume, jobLinks);

        return aiReportRepository.save(report);
    }


    private String extractTextFromResume(String filePath)
            throws IOException, TikaException {

        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("Resume not found: " + filePath);
        }
        return new Tika().parseToString(file);
    }

    private AIResponseDTO analyzeWithGPT(String resumeText) throws IOException {

        String prompt = """
        You are an Expert AI Resume Analyzer.

        Return ONLY valid JSON in this EXACT format:

        {
          "extractedName": "",
          "extractedSkills": ["Java", "Spring Boot"],
          "extractedExperience": "",
          "extractedEducation": "",
          "recommendedJobs": "",
          "resumeScore": ,
          "summary": "",
          "analysisFeedback": ""
        }

        Rules:
        - extractedSkills MUST be a JSON array of strings
        - Do NOT return comma-separated text
        - Do NOT add extra fields

        Resume Text:
        """ + resumeText;

        ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model("gpt-4o-mini")
                .messages(List.of(
                        new ChatMessage("system", "You are a professional resume analyzer."),
                        new ChatMessage("user", prompt)
                ))
                .temperature(0.4)
                .maxTokens(600)
                .build();

        String response = openAiService
                .createChatCompletion(request)
                .getChoices()
                .get(0)
                .getMessage()
                .getContent();

        return objectMapper.readValue(response, AIResponseDTO.class);
    }

    private List<String> fetchRealTimeJobs(List<String> skills) {

        if (skills == null || skills.isEmpty()) return List.of();

        String query = skills.stream()
                .map(String::trim)
                .filter(s -> s.length() > 2)
                .limit(3)
                .collect(Collectors.joining(" OR "));

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("jsearch.p.rapidapi.com")
                        .path("/search")
                        .queryParam("query", query)
                        .queryParam("num_pages", 1)
                        .queryParam("country", "india")
                        .build()
                )
                .header("X-RapidAPI-Key", rapidApiKey)
                .header("X-RapidAPI-Host", rapidApiHost)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(json -> {
                    List<String> links = new ArrayList<>();
                    JsonNode data = json.get("data");

                    if (data != null && data.isArray()) {
                        for (JsonNode job : data) {
                            if (job.hasNonNull("job_apply_link")) {
                                links.add(job.get("job_apply_link").asText());
                            } else if (job.hasNonNull("job_google_link")) {
                                links.add(job.get("job_google_link").asText());
                            }
                            if (links.size() == 3) break;
                        }
                    }
                    return links;
                })
                .onErrorResume(ex -> {
                    System.err.println("JSearch API error: " + ex.getMessage());
                    return Mono.just(List.of());
                })
                .block();
    }

    private AIReport mapToEntity(
            AIResponseDTO dto,
            Resume resume,
            List<String> jobLinks
    ) {
        AIReport report = new AIReport();

        report.setResume(resume);
        report.setExtractedName(dto.getExtractedName());

        report.setExtractedSkills(String.join(", ", dto.getExtractedSkills()));

        report.setExtractedExperience(dto.getExtractedExperience());
        report.setExtractedEducation(dto.getExtractedEducation());
        report.setRecommendedJobs(dto.getRecommendedJobs());
        report.setResumeScore(dto.getResumeScore() != null ? dto.getResumeScore() : 0.0);
        report.setSummary(dto.getSummary());
        report.setAnalysisFeedback(dto.getAnalysisFeedback());
        report.setJobLinks(jobLinks);

        return report;
    }

    public List<AIReport> getReportsByUser(Long userId) {
        return aiReportRepository
                .findByResume_User_IdOrderByGeneratedAtDesc(userId);
    }

    public Optional<AIReport> getExistingReport(Long resumeId) {
        return aiReportRepository.findByResume_Id(resumeId);
    }
}
