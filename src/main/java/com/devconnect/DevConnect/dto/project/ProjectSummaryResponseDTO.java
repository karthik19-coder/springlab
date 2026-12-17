package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Schema(description = "Summary project payload returned in project list, skill search, and developer-projects endpoints")
public class ProjectSummaryResponseDTO {

    @Schema(description = "Unique project identifier", example = "10")
    private Long id;

    @Schema(description = "Project title", example = "DevConnect Matchmaker")
    private String projectTitle;

    @Schema(description = "Project description", example = "A platform connecting developers with collaborative open-source projects.")
    private String description;

    @Schema(description = "GitHub repository URL", example = "https://github.com/aaravsharma/devconnect-matchmaker")
    private String githubUrl;

    @Schema(description = "Sorted list of technology skill names", example = "[\"Java\", \"PostgreSQL\", \"Spring Boot\"]")
    private List<String> techStack;

    @Schema(description = "Owner developer ID", example = "1")
    private Long ownerId;

    @Schema(description = "Owner developer name", example = "Aarav Sharma")
    private String ownerName;

    @Schema(description = "Timestamp when the project was created", example = "2026-12-17T22:05:00")
    private LocalDateTime createdAt;

    public ProjectSummaryResponseDTO() {}

    public static ProjectSummaryResponseDTO from(Project project) {
        ProjectSummaryResponseDTO dto = new ProjectSummaryResponseDTO();
        dto.id = project.getProjectId();
        dto.projectTitle = project.getProjectTitle();
        dto.description = project.getDescription();
        dto.githubUrl = project.getGithubUrl();

        if (project.getTechStack() != null) {
            dto.techStack = project.getTechStack()
                    .stream()
                    .map(Skill::getName)
                    .sorted()
                    .collect(Collectors.toList());
        } else {
            dto.techStack = List.of();
        }

        if (project.getOwner() != null) {
            dto.ownerId = project.getOwner().getDeveloperId();
            dto.ownerName = project.getOwner().getName();
        }

        dto.createdAt = project.getCreatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

