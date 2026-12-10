package com.resumeiq.repository; import com.resumeiq.entity.Analysis; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface AnalysisRepository extends JpaRepository<Analysis,Long>{ List<Analysis> findByResumeIdOrderByCreatedAtDesc(Long resumeId); }
