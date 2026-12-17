package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Schema(description = "Request payload for partially updating an existing project (PATCH). Omitted fields remain unchanged. Explicit null clears nullable fields (githubUrl, techStack) and is rejected for required fields.")
public class PatchProjectRequestDTO {

    @Schema(description = "Updated project title (cannot be null or blank if supplied)", example = "DevConnect Matchmaker Pro")
    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @Schema(description = "Updated project description (cannot be null or blank if supplied)", example = "Enhanced collaboration and skill-matching workflows.")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @Schema(description = "Updated owner developer ID (cannot be null if supplied)", example = "1")
    private Long ownerId;

    @Schema(description = "Updated GitHub URL (explicit null clears the value)", example = "https://github.com/aaravsharma/devconnect-pro", nullable = true)
    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @Schema(description = "Updated tech stack skill names (explicit null or empty list clears techStack)", example = "[\"Java\", \"Spring Boot\", \"Kafka\"]", nullable = true)
    private List<String> techStack;

    @JsonIgnore
    private boolean projectTitlePresent;
    @JsonIgnore
    private boolean descriptionPresent;
    @JsonIgnore
    private boolean ownerIdPresent;
    @JsonIgnore
    private boolean githubUrlPresent;
    @JsonIgnore
    private boolean techStackPresent;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitlePresent = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlPresent = true;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackPresent = true;
    }

    public boolean isProjectTitlePresent() {
        return projectTitlePresent;
    }

    public boolean isDescriptionPresent() {
        return descriptionPresent;
    }

    public boolean isOwnerIdPresent() {
        return ownerIdPresent;
    }

    public boolean isGithubUrlPresent() {
        return githubUrlPresent;
    }

    public boolean isTechStackPresent() {
        return techStackPresent;
    }
}

