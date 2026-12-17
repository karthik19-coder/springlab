package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Schema(description = "Request payload for partially updating a developer profile (PATCH). Omitted fields remain unchanged. Explicit null clears nullable fields (githubUrl, linkedInUrl, skills) and is rejected for required fields.")
public class PatchDeveloperRequestDTO {

    @Schema(description = "Updated full name (cannot be null or blank if supplied)", example = "Aarav Sharma")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Schema(description = "Updated unique email address (cannot be null or blank if supplied)", example = "aarav.patch@devconnect.io")
    @Email(message = "Email must be a valid email address.")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Schema(description = "Updated unique phone number in E.164 format (cannot be null or blank if supplied)", example = "+919876543212")
    @Size(min = 8, max = 16, message = "Phone number must be between 8 and 16 length")
    @Pattern(
            regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
    )
    private String phoneNumber;

    @Schema(description = "Updated biography (cannot be null or blank if supplied)", example = "Principal backend engineer focused on microservices.")
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @Schema(description = "Updated GitHub profile URL (explicit null clears the value)", example = "https://github.com/aarav-patched", nullable = true)
    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @Schema(description = "Updated LinkedIn profile URL (explicit null clears the value)", example = "https://linkedin.com/in/aarav-patched", nullable = true)
    @URL(message = "Please enter a valid URL")
    private String linkedInUrl;

    @Schema(description = "Updated years of experience (cannot be null if supplied)", example = "7.0")
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Schema(description = "Updated list of skill names (explicit null or empty list clears skills)", example = "[\"Java\", \"Spring Boot\", \"Kafka\"]", nullable = true)
    private List<String> skills;

    @JsonIgnore
    private boolean namePresent;
    @JsonIgnore
    private boolean emailPresent;
    @JsonIgnore
    private boolean phoneNumberPresent;
    @JsonIgnore
    private boolean bioPresent;
    @JsonIgnore
    private boolean githubUrlPresent;
    @JsonIgnore
    private boolean linkedInUrlPresent;
    @JsonIgnore
    private boolean yearsOfExperiencePresent;
    @JsonIgnore
    private boolean skillsPresent;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberPresent = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioPresent = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlPresent = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlPresent = true;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperiencePresent = true;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsPresent = true;
    }

    public boolean isNamePresent() {
        return namePresent;
    }

    public boolean isEmailPresent() {
        return emailPresent;
    }

    public boolean isPhoneNumberPresent() {
        return phoneNumberPresent;
    }

    public boolean isBioPresent() {
        return bioPresent;
    }

    public boolean isGithubUrlPresent() {
        return githubUrlPresent;
    }

    public boolean isLinkedInUrlPresent() {
        return linkedInUrlPresent;
    }

    public boolean isYearsOfExperiencePresent() {
        return yearsOfExperiencePresent;
    }

    public boolean isSkillsPresent() {
        return skillsPresent;
    }
}

