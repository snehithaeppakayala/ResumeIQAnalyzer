package com.Saihitesh.ResumeAnalyzer.ResumeFolder;

import com.Saihitesh.ResumeAnalyzer.AiReport.AIReport;
import com.Saihitesh.ResumeAnalyzer.UserFolder.User;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "resumes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private String fileType;
    private LocalDateTime uploadedAt;
    private String filePath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference(value = "user-resume")
    private User user;

    @OneToOne(mappedBy = "resume", cascade = CascadeType.ALL)
    @JsonManagedReference(value = "resume-report")
    private AIReport aiReport;

    public Resume(String fileName, String fileType, String filePath, User user) {
        this.fileName = fileName;
        this.fileType = fileType;
        this.filePath = filePath;
        this.uploadedAt = LocalDateTime.now();
        this.user = user;
    }
}
