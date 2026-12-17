package com.devconnect.DevConnect.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Schema(description = "Request payload for fully replacing an existing project (PUT)")
public class UpdateProjectRequestDTO {

    @Schema(description = "Title of the project (unique per owner)", example = "DevConnect Matchmaker v2")
    @NotBlank(message = "Project title is required and must not be blank")
    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @Schema(description = "Detailed description of the project", example = "Updated microservices architecture for DevConnect.")
    @NotBlank(message = "Project description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @Schema(description = "ID of the developer who owns this project", example = "1")
    @NotNull(message = "Owner ID is required")
    private Long ownerId;

    @Schema(description = "GitHub repository URL (set to null to clear)", example = "https://github.com/aaravsharma/devconnect-v2")
    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @Schema(description = "Complete list of tech stack skills replacing existing ones (empty or null clears techStack)", example = "[\"Java\", \"Docker\", \"Redis\"]")
    private List<String> techStack;

    public UpdateProjectRequestDTO() {}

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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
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
}

