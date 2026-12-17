package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Developer;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Summary of the developer who owns a project")
public class ProjectOwnerDTO {

    @Schema(description = "Owner developer ID", example = "1")
    private Long id;

    @Schema(description = "Owner full name", example = "Aarav Sharma")
    private String name;

    @Schema(description = "Owner email address", example = "aarav.sharma@devconnect.io")
    private String email;

    public ProjectOwnerDTO() {}

    public static ProjectOwnerDTO from(Developer developer) {
        if (developer == null) {
            return null;
        }
        ProjectOwnerDTO dto = new ProjectOwnerDTO();
        dto.id = developer.getDeveloperId();
        dto.name = developer.getName();
        dto.email = developer.getEmail();
        return dto;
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
}

