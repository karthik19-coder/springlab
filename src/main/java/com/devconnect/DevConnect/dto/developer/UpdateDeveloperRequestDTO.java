package com.devconnect.DevConnect.dto.developer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Schema(description = "Request payload for fully replacing a developer profile (PUT)")
public class UpdateDeveloperRequestDTO {

    @Schema(description = "Full name of the developer", example = "Aarav Sharma")
    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Schema(description = "Unique email address of the developer", example = "aarav.updated@devconnect.io")
    @NotBlank(message = "Email is required and must not be blank")
    @Email(message = "Email must be a valid email address.")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Schema(description = "Unique phone number in E.164 international format", example = "+919876543211")
    @NotBlank(message = "Phone is required and must not be blank")
    @Size(min = 8, max = 16, message = "Phone number must be between 8 and 16 length")
    @Pattern(
            regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
    )
    private String phoneNumber;

    @Schema(description = "Developer biography", example = "Senior Java & Cloud Architect building scalable APIs.")
    @NotBlank(message = "Bio is required and must not be empty")
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @Schema(description = "GitHub profile URL (set to null to clear)", example = "https://github.com/aarav-dev")
    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @Schema(description = "LinkedIn profile URL (set to null to clear)", example = "https://linkedin.com/in/aarav-dev")
    @URL(message = "Please enter a valid URL")
    private String linkedInUrl;

    @Schema(description = "Total years of experience", example = "6.0")
    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Schema(description = "Complete list of technical skills replacing existing skills (empty or null clears skills)", example = "[\"Java\", \"Docker\", \"Kubernetes\"]")
    private List<String> skills;

    public UpdateDeveloperRequestDTO() {}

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}

