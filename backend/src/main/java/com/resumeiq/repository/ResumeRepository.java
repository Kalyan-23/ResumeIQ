package com.resumeiq.repository; import com.resumeiq.entity.Resume; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ResumeRepository extends JpaRepository<Resume,Long>{ List<Resume> findByUserIdOrderByCreatedAtDesc(Long userId); }
