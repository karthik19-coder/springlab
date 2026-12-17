package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.ErrorResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
@Tag(name = "Developer API", description = "Operations for managing developer profiles and skill searches")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @Operation(
            summary = "Get all developers",
            description = "Retrieves a summary list of all registered developers. Returns 404 when no developers exist."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Developers retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = DeveloperSummaryResponseDTO.class)),
                            examples = @ExampleObject(
                                    name = "DeveloperListExample",
                                    value = "[{\"id\":1,\"name\":\"Aarav Sharma\",\"email\":\"aarav.sharma@devconnect.io\",\"yearsOfExperience\":4.5,\"skills\":[\"Java\",\"PostgreSQL\",\"Spring Boot\"],\"activeProjectCount\":1}]"
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "No developers found", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<DeveloperSummaryResponseDTO>> getDevelopers() {
        List<DeveloperSummaryResponseDTO> allDevelopers = developerService.getAllDevelopers();
        if (allDevelopers == null || allDevelopers.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(allDevelopers);
    }

    @Operation(
            summary = "Get developer by ID",
            description = "Retrieves the full developer profile for the specified developer ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Developer found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DeveloperResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "DeveloperDetailExample",
                                    value = "{\"id\":1,\"name\":\"Aarav Sharma\",\"email\":\"aarav.sharma@devconnect.io\",\"bio\":\"Backend engineer specializing in Java and Spring Boot.\",\"yearsOfExperience\":4.5,\"githubUrl\":\"https://github.com/aaravsharma\",\"linkedinUrl\":\"https://linkedin.com/in/aaravsharma\",\"skills\":[\"Java\",\"PostgreSQL\",\"Spring Boot\"],\"activeProjectCount\":1,\"createdAt\":\"2026-12-17T22:00:00\",\"updatedAt\":\"2026-12-17T22:00:00\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Developer not found with the specified ID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "DeveloperNotFoundExample",
                                    value = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Developer not found with id : 999\",\"path\":\"/api/v1/developers/999\",\"timestamp\":\"2026-12-17T22:00:00\"}"
                            )
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperById(
            @Parameter(description = "Unique ID of the developer", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    @Operation(
            summary = "Search developers by skill",
            description = "Finds all developers matching the specified skill name (case-insensitive). Returns 404 when no matching developers are found."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Matching developers retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = DeveloperSummaryResponseDTO.class)),
                            examples = @ExampleObject(
                                    name = "DeveloperSkillSearchExample",
                                    value = "[{\"id\":1,\"name\":\"Aarav Sharma\",\"email\":\"aarav.sharma@devconnect.io\",\"yearsOfExperience\":4.5,\"skills\":[\"Java\",\"PostgreSQL\",\"Spring Boot\"],\"activeProjectCount\":1}]"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Missing or blank skill query parameter",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "No developers found with the given skill", content = @Content)
    })
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperSummaryResponseDTO>> getDeveloperBySkill(
            @Parameter(description = "Skill name to filter by (case-insensitive)", example = "Java", required = true)
            @RequestParam String skill) {
        List<DeveloperSummaryResponseDTO> developers = developerService.getDevelopersBySkill(skill);
        if (developers == null || developers.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(developers);
    }

    @Operation(
            summary = "Create a new developer",
            description = "Creates a new developer profile and associates any provided skills. Rejects duplicate email or phone number with 409 Conflict."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Developer created successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DeveloperResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "DeveloperCreatedExample",
                                    value = "{\"id\":1,\"name\":\"Aarav Sharma\",\"email\":\"aarav.sharma@devconnect.io\",\"bio\":\"Backend engineer specializing in Java and Spring Boot.\",\"yearsOfExperience\":4.5,\"githubUrl\":\"https://github.com/aaravsharma\",\"linkedinUrl\":\"https://linkedin.com/in/aaravsharma\",\"skills\":[\"Java\",\"PostgreSQL\",\"Spring Boot\"],\"activeProjectCount\":0,\"createdAt\":\"2026-12-17T22:00:00\",\"updatedAt\":\"2026-12-17T22:00:00\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request body or field validation failure",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Developer already exists with the same email or phone number",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "DeveloperConflictExample",
                                    value = "{\"status\":409,\"error\":\"Conflict\",\"message\":\"Developer already exists with email : aarav.sharma@devconnect.io\",\"path\":\"/api/v1/developers\",\"timestamp\":\"2026-12-17T22:00:00\"}"
                            )
                    )
            )
    })
    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Developer creation payload",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CreateDeveloperRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "CreateDeveloperExample",
                                    value = "{\"name\":\"Aarav Sharma\",\"email\":\"aarav.sharma@devconnect.io\",\"phoneNumber\":\"+919876543210\",\"bio\":\"Backend engineer specializing in Java and Spring Boot.\",\"githubUrl\":\"https://github.com/aaravsharma\",\"linkedInUrl\":\"https://linkedin.com/in/aaravsharma\",\"yearsOfExperience\":4.5,\"skills\":[\"Java\",\"Spring Boot\",\"PostgreSQL\"]}"
                            )
                    )
            )
            @Valid @RequestBody CreateDeveloperRequestDTO createDeveloperRequestDTO) {
        DeveloperResponseDTO response = developerService.createDeveloper(createDeveloperRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Fully replace a developer (PUT)",
            description = "Replaces all updatable fields of an existing developer while preserving database ID, createdAt timestamp, and project relationships."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Developer updated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DeveloperResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "DeveloperPutResponseExample",
                                    value = "{\"id\":1,\"name\":\"Aarav Sharma Updated\",\"email\":\"aarav.updated@devconnect.io\",\"bio\":\"Senior Java & Cloud Architect.\",\"yearsOfExperience\":6.0,\"githubUrl\":\"https://github.com/aarav-dev\",\"linkedinUrl\":\"https://linkedin.com/in/aarav-dev\",\"skills\":[\"Docker\",\"Java\",\"Kubernetes\"],\"activeProjectCount\":1,\"createdAt\":\"2026-12-17T22:00:00\",\"updatedAt\":\"2026-12-17T22:15:00\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation failure on request payload",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Developer not found with the specified ID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Updated email or phone number conflicts with another developer",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @Parameter(description = "Unique ID of the developer to replace", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Complete developer replacement payload",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateDeveloperRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "PutDeveloperExample",
                                    value = "{\"name\":\"Aarav Sharma Updated\",\"email\":\"aarav.updated@devconnect.io\",\"phoneNumber\":\"+919876543211\",\"bio\":\"Senior Java & Cloud Architect.\",\"githubUrl\":\"https://github.com/aarav-dev\",\"linkedInUrl\":\"https://linkedin.com/in/aarav-dev\",\"yearsOfExperience\":6.0,\"skills\":[\"Java\",\"Docker\",\"Kubernetes\"]}"
                            )
                    )
            )
            @Valid @RequestBody UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, updateDeveloperRequestDTO));
    }

    @Operation(
            summary = "Partially update a developer (PATCH)",
            description = "Updates only the fields explicitly supplied in the request body. Omitted fields remain unchanged. Explicit null clears nullable fields (githubUrl, linkedInUrl, skills) and returns 400 Bad Request for required fields."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Developer partially updated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = DeveloperResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "DeveloperPatchResponseExample",
                                    value = "{\"id\":1,\"name\":\"Aarav Sharma Updated\",\"email\":\"aarav.updated@devconnect.io\",\"bio\":\"Principal backend engineer focused on microservices.\",\"yearsOfExperience\":7.0,\"githubUrl\":\"https://github.com/aarav-dev\",\"linkedinUrl\":\"https://linkedin.com/in/aarav-dev\",\"skills\":[\"Docker\",\"Java\",\"Kubernetes\"],\"activeProjectCount\":1,\"createdAt\":\"2026-12-17T22:00:00\",\"updatedAt\":\"2026-12-17T22:20:00\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid field value or explicit null supplied for a required field",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Developer not found with the specified ID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Updated email or phone number conflicts with another developer",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    })
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @Parameter(description = "Unique ID of the developer to update", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Partial developer update payload",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PatchDeveloperRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "PatchDeveloperExample",
                                    value = "{\"bio\":\"Principal backend engineer focused on microservices.\",\"yearsOfExperience\":7.0}"
                            )
                    )
            )
            @Valid @RequestBody PatchDeveloperRequestDTO patchDeveloperRequestDTO) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, patchDeveloperRequestDTO));
    }
}
