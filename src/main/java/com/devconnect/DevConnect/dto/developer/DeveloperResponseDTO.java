package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Schema(description = "Detailed developer profile response payload")
public class DeveloperResponseDTO {

    @Schema(description = "Unique developer identifier", example = "1")
    private Long id;

    @Schema(description = "Full name of the developer", example = "Aarav Sharma")
    private String name;

    @Schema(description = "Developer email address", example = "aarav.sharma@devconnect.io")
    private String email;

    @Schema(description = "Developer biography", example = "Backend engineer specializing in Java, Spring Boot, and distributed systems.")
    private String bio;

    @Schema(description = "Years of experience", example = "4.5")
    private Double yearsOfExperience;

    @Schema(description = "GitHub profile URL", example = "https://github.com/aaravsharma")
    private String githubUrl;

    @Schema(description = "LinkedIn profile URL", example = "https://linkedin.com/in/aaravsharma")
    private String linkedinUrl;

    @Schema(description = "Sorted list of skill names associated with the developer", example = "[\"Java\", \"PostgreSQL\", \"Spring Boot\"]")
    private List<String> skills;

    @Schema(description = "Number of projects owned by the developer", example = "2")
    private int activeProjectCount;

    @Schema(description = "Timestamp when the developer profile was created", example = "2026-12-17T22:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp when the developer profile was last updated", example = "2026-12-17T22:10:00")
    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {}

    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.id = developer.getDeveloperId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.bio = developer.getBio();
        response.yearsOfExperience = developer.getYearsOfExperience();
        response.githubUrl = developer.getGitHubURL();
        response.linkedinUrl = developer.getLinkedInURL();

        if (developer.getSkills() != null) {
            response.skills = developer.getSkills()
                    .stream()
                    .map(Skill::getName)
                    .sorted()
                    .collect(Collectors.toList());
        } else {
            response.skills = List.of();
        }

        response.activeProjectCount = developer.getActiveProjectCount();
        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();

        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public int getActiveProjectCount() {
        return activeProjectCount;
    }

    public void setActiveProjectCount(int activeProjectCount) {
        this.activeProjectCount = activeProjectCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
