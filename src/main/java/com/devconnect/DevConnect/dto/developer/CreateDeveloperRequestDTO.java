package com.devconnect.DevConnect.dto.developer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Schema(description = "Request payload for creating a new developer profile")
public class CreateDeveloperRequestDTO {

    @Schema(description = "Full name of the developer", example = "Aarav Sharma")
    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Schema(description = "Unique email address of the developer", example = "aarav.sharma@devconnect.io")
    @NotBlank(message = "Email is required and must not be blank")
    @Email(message = "Email must be a valid email address.")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Schema(description = "Unique phone number in E.164 international format", example = "+919876543210")
    @NotBlank(message = "Phone is required and must not be blank")
    @Size(min = 8, max = 16, message = "Phone number must be between 8 and 16 length")
    @Pattern(
            regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
    )
    private String phoneNumber;

    @Schema(description = "Short biography describing the developer's background", example = "Backend engineer specializing in Java, Spring Boot, and distributed systems.")
    @NotBlank(message = "Bio is required and must not be empty")
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @Schema(description = "Optional GitHub profile URL", example = "https://github.com/aaravsharma")
    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @Schema(description = "Optional LinkedIn profile URL", example = "https://linkedin.com/in/aaravsharma")
    @URL(message = "Please enter a valid URL")
    private String linkedInUrl;

    @Schema(description = "Total years of software engineering experience", example = "4.5")
    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Schema(description = "Optional list of technical skill names", example = "[\"Java\", \"Spring Boot\", \"PostgreSQL\"]")
    private List<String> skills;

    public CreateDeveloperRequestDTO() {}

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
