package com.Saihitesh.ResumeAnalyzer.AiReport;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AIReportRepository extends JpaRepository<AIReport,Long> {

    Optional<AIReport> findByResume_Id(Long resumeId);
    List<AIReport> findByResume_User_IdOrderByGeneratedAtDesc(Long userId);

}
