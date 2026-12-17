package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.ErrorResponseDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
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
@RequestMapping("/api/v1/projects")
@Tag(name = "Project API", description = "Operations for managing projects, tech stack searches, and developer-project lookups")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Operation(
            summary = "Get all projects",
            description = "Retrieves a summary list of all projects. Returns 404 when no projects exist."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Projects retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = ProjectSummaryResponseDTO.class)),
                            examples = @ExampleObject(
                                    name = "ProjectListExample",
                                    value = "[{\"id\":10,\"projectTitle\":\"DevConnect Matchmaker\",\"description\":\"A platform connecting developers with open-source projects.\",\"githubUrl\":\"https://github.com/aaravsharma/devconnect-matchmaker\",\"techStack\":[\"Java\",\"PostgreSQL\",\"Spring Boot\"],\"ownerId\":1,\"ownerName\":\"Aarav Sharma\",\"createdAt\":\"2026-12-17T22:05:00\"}]"
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "No projects found", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<ProjectSummaryResponseDTO>> getAllProjects() {
        List<ProjectSummaryResponseDTO> projects = projectService.getAllProjects();
        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(projects);
    }

    @Operation(
            summary = "Get project by ID",
            description = "Retrieves detailed project information including owner summary and tech stack for the specified project ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Project found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProjectResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ProjectDetailExample",
                                    value = "{\"id\":10,\"projectTitle\":\"DevConnect Matchmaker\",\"description\":\"A platform connecting developers with open-source projects.\",\"githubUrl\":\"https://github.com/aaravsharma/devconnect-matchmaker\",\"techStack\":[\"Java\",\"PostgreSQL\",\"Spring Boot\"],\"ownerId\":1,\"owner\":{\"id\":1,\"name\":\"Aarav Sharma\",\"email\":\"aarav.sharma@devconnect.io\"},\"memberCount\":0,\"createdAt\":\"2026-12-17T22:05:00\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Project not found with the specified ID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ProjectNotFoundExample",
                                    value = "{\"status\":404,\"error\":\"Not Found\",\"message\":\"Project not found with id : 999\",\"path\":\"/api/v1/projects/999\",\"timestamp\":\"2026-12-17T22:05:00\"}"
                            )
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(
            @Parameter(description = "Unique ID of the project", example = "10", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @Operation(
            summary = "Search projects by skill",
            description = "Finds all projects whose tech stack includes the specified skill name (case-insensitive). Returns 404 when no matching projects are found."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Matching projects retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = ProjectSummaryResponseDTO.class)),
                            examples = @ExampleObject(
                                    name = "ProjectSkillSearchExample",
                                    value = "[{\"id\":10,\"projectTitle\":\"DevConnect Matchmaker\",\"description\":\"A platform connecting developers with open-source projects.\",\"githubUrl\":\"https://github.com/aaravsharma/devconnect-matchmaker\",\"techStack\":[\"Java\",\"PostgreSQL\",\"Spring Boot\"],\"ownerId\":1,\"ownerName\":\"Aarav Sharma\",\"createdAt\":\"2026-12-17T22:05:00\"}]"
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
            @ApiResponse(responseCode = "404", description = "No projects found matching the skill", content = @Content)
    })
    @GetMapping("/search")
    public ResponseEntity<List<ProjectSummaryResponseDTO>> getProjectsBySkill(
            @Parameter(description = "Skill or technology name to filter by (case-insensitive)", example = "Spring Boot", required = true)
            @RequestParam String skill) {
        List<ProjectSummaryResponseDTO> projects = projectService.getProjectsBySkill(skill);
        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(projects);
    }

    @Operation(
            summary = "Get projects by developer ID",
            description = "Retrieves all projects owned by or associated with the given developer ID. Returns 404 if the developer does not exist or has no projects."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Projects for developer retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = ProjectSummaryResponseDTO.class)),
                            examples = @ExampleObject(
                                    name = "ProjectsByDeveloperExample",
                                    value = "[{\"id\":10,\"projectTitle\":\"DevConnect Matchmaker\",\"description\":\"A platform connecting developers with open-source projects.\",\"githubUrl\":\"https://github.com/aaravsharma/devconnect-matchmaker\",\"techStack\":[\"Java\",\"PostgreSQL\",\"Spring Boot\"],\"ownerId\":1,\"ownerName\":\"Aarav Sharma\",\"createdAt\":\"2026-12-17T22:05:00\"}]"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Developer not found or developer has no associated projects",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    })
    @GetMapping("/developers/{id}")
    public ResponseEntity<List<ProjectSummaryResponseDTO>> getProjectsByDeveloperId(
            @Parameter(description = "ID of the developer whose projects to retrieve", example = "1", required = true)
            @PathVariable Long id) {
        List<ProjectSummaryResponseDTO> projects = projectService.getProjectsByDeveloperId(id);
        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(projects);
    }

    @Operation(
            summary = "Create a new project",
            description = "Creates a project linked to an existing owner developer ID and resolves its tech stack skills. Rejects duplicate project titles for the same owner with 409 Conflict."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Project created successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProjectResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ProjectCreatedExample",
                                    value = "{\"id\":10,\"projectTitle\":\"DevConnect Matchmaker\",\"description\":\"A platform connecting developers with open-source projects.\",\"githubUrl\":\"https://github.com/aaravsharma/devconnect-matchmaker\",\"techStack\":[\"Java\",\"PostgreSQL\",\"Spring Boot\"],\"ownerId\":1,\"owner\":{\"id\":1,\"name\":\"Aarav Sharma\",\"email\":\"aarav.sharma@devconnect.io\"},\"memberCount\":0,\"createdAt\":\"2026-12-17T22:05:00\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid project request payload",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Referenced owner developer ID does not exist",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "A project with the same title already exists for this owner",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ProjectConflictExample",
                                    value = "{\"status\":409,\"error\":\"Conflict\",\"message\":\"Project already exists with projectTitle : DevConnect Matchmaker\",\"path\":\"/api/v1/projects\",\"timestamp\":\"2026-12-17T22:05:00\"}"
                            )
                    )
            )
    })
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Project creation payload",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CreateProjectRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "CreateProjectExample",
                                    value = "{\"projectTitle\":\"DevConnect Matchmaker\",\"description\":\"A platform connecting developers with open-source projects.\",\"ownerId\":1,\"githubUrl\":\"https://github.com/aaravsharma/devconnect-matchmaker\",\"techStack\":[\"Java\",\"Spring Boot\",\"PostgreSQL\"]}"
                            )
                    )
            )
            @Valid @RequestBody CreateProjectRequestDTO createProjectRequestDTO) {
        ProjectResponseDTO created = projectService.createProject(createProjectRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Fully replace a project (PUT)",
            description = "Replaces all updatable fields of an existing project while preserving database ID, createdAt timestamp, and enrolled members."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Project updated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProjectResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ProjectPutResponseExample",
                                    value = "{\"id\":10,\"projectTitle\":\"DevConnect Matchmaker v2\",\"description\":\"Updated microservices architecture for DevConnect.\",\"githubUrl\":\"https://github.com/aaravsharma/devconnect-v2\",\"techStack\":[\"Docker\",\"Java\",\"Redis\"],\"ownerId\":1,\"owner\":{\"id\":1,\"name\":\"Aarav Sharma\",\"email\":\"aarav.sharma@devconnect.io\"},\"memberCount\":0,\"createdAt\":\"2026-12-17T22:05:00\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid project replacement payload",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Project or referenced owner developer not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Project title conflicts with another project owned by the same developer",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(
            @Parameter(description = "Unique ID of the project to replace", example = "10", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Complete project replacement payload",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateProjectRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "PutProjectExample",
                                    value = "{\"projectTitle\":\"DevConnect Matchmaker v2\",\"description\":\"Updated microservices architecture for DevConnect.\",\"ownerId\":1,\"githubUrl\":\"https://github.com/aaravsharma/devconnect-v2\",\"techStack\":[\"Java\",\"Docker\",\"Redis\"]}"
                            )
                    )
            )
            @Valid @RequestBody UpdateProjectRequestDTO updateProjectRequestDTO) {
        return ResponseEntity.ok(projectService.replaceProject(id, updateProjectRequestDTO));
    }

    @Operation(
            summary = "Partially update a project (PATCH)",
            description = "Updates only the fields explicitly supplied in the request body. Omitted fields remain unchanged. Explicit null clears nullable fields (githubUrl, techStack) and returns 400 Bad Request for required fields."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Project partially updated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProjectResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ProjectPatchResponseExample",
                                    value = "{\"id\":10,\"projectTitle\":\"DevConnect Matchmaker v2\",\"description\":\"Enhanced collaboration and skill-matching workflows.\",\"githubUrl\":\"https://github.com/aaravsharma/devconnect-v2\",\"techStack\":[\"Docker\",\"Java\",\"Redis\"],\"ownerId\":1,\"owner\":{\"id\":1,\"name\":\"Aarav Sharma\",\"email\":\"aarav.sharma@devconnect.io\"},\"memberCount\":0,\"createdAt\":\"2026-12-17T22:05:00\"}"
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
                    description = "Project or referenced owner developer not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Updated project title conflicts with another project owned by the same developer",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class)
                    )
            )
    })
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @Parameter(description = "Unique ID of the project to update", example = "10", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Partial project update payload",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PatchProjectRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "PatchProjectExample",
                                    value = "{\"description\":\"Enhanced collaboration and skill-matching workflows.\"}"
                            )
                    )
            )
            @Valid @RequestBody PatchProjectRequestDTO patchProjectRequestDTO) {
        return ResponseEntity.ok(projectService.updateProject(id, patchProjectRequestDTO));
    }
}
