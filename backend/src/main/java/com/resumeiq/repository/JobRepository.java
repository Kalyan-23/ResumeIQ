package com.resumeiq.repository; import com.resumeiq.entity.Job; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface JobRepository extends JpaRepository<Job,Long>{ List<Job> findByActiveTrueOrderByCreatedAtDesc(); }
