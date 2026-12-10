package com.resumeiq.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="jobs") public class Job { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @Column(nullable=false) public String title; @Column(length=12000,nullable=false) public String description; public String location; public String requiredSkills; public String preferredSkills; public Integer minExperienceYears=0; public boolean active=true; public Instant createdAt=Instant.now(); }
