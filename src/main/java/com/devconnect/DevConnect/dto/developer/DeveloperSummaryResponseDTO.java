package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.stream.Collectors;

@Schema(description = "Summary developer payload returned in developer list and search endpoints")
public class DeveloperSummaryResponseDTO {

    @Schema(description = "Unique developer identifier", example = "1")
    private Long id;

    @Schema(description = "Full name of the developer", example = "Aarav Sharma")
    private String name;

    @Schema(description = "Developer email address", example = "aarav.sharma@devconnect.io")
    private String email;

    @Schema(description = "Years of software engineering experience", example = "4.5")
    private Double yearsOfExperience;

    @Schema(description = "Sorted list of skill names", example = "[\"Java\", \"PostgreSQL\", \"Spring Boot\"]")
    private List<String> skills;

    @Schema(description = "Number of projects owned by the developer", example = "2")
    private int activeProjectCount;

    public DeveloperSummaryResponseDTO() {}

    public static DeveloperSummaryResponseDTO from(Developer developer) {
        DeveloperSummaryResponseDTO summary = new DeveloperSummaryResponseDTO();
        summary.id = developer.getDeveloperId();
        summary.name = developer.getName();
        summary.email = developer.getEmail();
        summary.yearsOfExperience = developer.getYearsOfExperience();
        if (developer.getSkills() != null) {
            summary.skills = developer.getSkills()
                    .stream()
                    .map(Skill::getName)
                    .sorted()
                    .collect(Collectors.toList());
        } else {
            summary.skills = List.of();
        }
        summary.activeProjectCount = developer.getActiveProjectCount();
        return summary;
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

    public int getActiveProjectCount() {
        return activeProjectCount;
    }

    public void setActiveProjectCount(int activeProjectCount) {
        this.activeProjectCount = activeProjectCount;
    }
}

