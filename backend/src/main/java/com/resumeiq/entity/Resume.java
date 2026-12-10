package com.resumeiq.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="resumes") public class Resume { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public Long userId; public String originalFilename; public String storedFilename; @Column(length=30000) public String extractedText; public String extractedSkills; public Instant createdAt=Instant.now(); }
