package com.resumeiq.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="resume_analysis") public class Analysis { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public Long resumeId; public Long jobId; public double overallScore,skillScore,similarityScore,experienceScore,educationScore,projectsScore; @Column(length=4000) public String matchedSkills,missingSkills,recommendations; public Instant createdAt=Instant.now(); }
