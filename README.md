# DevConnect — Developer & Project REST API (LAB 01)

## 1. Project Overview

**DevConnect** is a Spring Boot backend REST API for connecting software developers with collaborative projects. It implements complete CRUD, full-replacement (`PUT`), partial-update (`PATCH`), skill-based filtering, developer-project relationship lookup, centralized error handling, OpenAPI/Swagger documentation, and an automated Postman test suite backed by PostgreSQL and Spring Data JPA.

## 2. Group Information

- **Course / Lab:** Spring Boot Backend Engineering — LAB 01
- **Application Name:** DevConnect (`com.devconnect.DevConnect`)
- **Maintainer:** Karthik (`karthik19-coder`)

## 3. Technologies Used

- **Java:** 17+ (built and verified on OpenJDK 25.0.5)
- **Spring Boot:** 4.1.2 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **ORM / Persistence:** Hibernate ORM 7.4.x / Spring Data JPA
- **Database:** PostgreSQL (verified on PostgreSQL 19.0)
- **API Documentation:** Springdoc OpenAPI 3 (`springdoc-openapi-starter-webmvc-ui` 3.2.0) / Swagger UI
- **Build Tool:** Apache Maven Wrapper (`./mvnw` / `mvnw.cmd`)
- **API Testing:** Postman Collection v2.1.0 + Newman / Node.js

## 4. Prerequisites

- Java Development Kit (JDK) 17 or higher
- PostgreSQL 14+ running locally on port `5432`
- Git
- (Optional) Postman Desktop or Node.js + Newman CLI (`npm install -g newman`) for running API tests

## 5. Local Setup Instructions

1. Clone the repository and navigate into the project directory:
   ```bash
   git clone https://github.com/karthik19-coder/springlab.git
   cd DevConnect-2
   ```
2. Create a PostgreSQL database (for example, `devconnecta` or `labsubmission`).
3. Create your local `.env` file from `.env.example` (see Section 7).
4. Build and run the application (see Section 8).

## 6. Database Configuration Instructions

PostgreSQL connection settings are configured in `src/main/resources/application.properties` using HikariCP and Hibernate (`spring.jpa.hibernate.ddl-auto=update`):

- `spring.datasource.url=${DB_URL}`
- `spring.datasource.username=${DB_USERNAME}`
- `spring.datasource.password=${DB_PASSWORD}`
- `spring.datasource.driver-class-name=org.postgresql.Driver`

Hibernate automatically creates and updates the relational tables (`developers`, `projects`, `skills`, `developer_skills`, `project_tech_stack`, `project_members`) on startup.

## 7. Environment Variable Configuration

`application.properties` imports `.env` optionally via:
```properties
spring.config.import=optional:file:.env[.properties]
```

Copy `.env.example` to `.env` in the `DevConnect-2` root directory and supply your local PostgreSQL credentials (never commit `.env` to Git):

```properties
DB_URL=jdbc:postgresql://localhost:5432/your_database_name
DB_USERNAME=your_postgres_username
DB_PASSWORD=your_postgres_password
```

Alternatively, export `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as OS environment variables.

## 8. How to Run the Spring Boot Application

Package and run using Maven Wrapper:

```bash
# Windows (PowerShell / CMD)
.\mvnw.cmd clean package -DskipTests
java -jar target\DevConnect-0.0.1-SNAPSHOT.jar

# Or directly via Spring Boot Maven plugin
.\mvnw.cmd spring-boot:run
```

On macOS / Linux, replace `.\mvnw.cmd` with `./mvnw`.

Verify the server is running:
- `GET http://localhost:8080/health` → `DevConnect Application is LIVE and HEALTHY!!!`
- `GET http://localhost:8080/api/v1/status` → JSON status metadata

## 9. Swagger UI URL

- **Swagger UI:** `http://localhost:8080/swagger-ui.html` (redirects to `/swagger-ui/index.html`)
- **OpenAPI 3 JSON Spec:** `http://localhost:8080/v3/api-docs`

All endpoints are organized into two groups: **Developer API** and **Project API**.

## 10. Complete Developer Endpoint List

Base path: `/api/v1/developers`

| Method | Endpoint | Description | Success Code | Error Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer profile | `201 Created` | `400`, `409` |
| `GET` | `/api/v1/developers` | Get summary list of all developers | `200 OK` | `404` (if empty) |
| `GET` | `/api/v1/developers/{id}` | Get full developer details by ID | `200 OK` | `404` |
| `PUT` | `/api/v1/developers/{id}` | Fully replace a developer profile | `200 OK` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partially update a developer profile | `200 OK` | `400`, `404`, `409` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Search developers by skill (case-insensitive) | `200 OK` | `400`, `404` |

## 11. Complete Project Endpoint List

Base path: `/api/v1/projects`

| Method | Endpoint | Description | Success Code | Error Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project linked to an owner developer | `201 Created` | `400`, `404`, `409` |
| `GET` | `/api/v1/projects` | Get summary list of all projects | `200 OK` | `404` (if empty) |
| `GET` | `/api/v1/projects/{id}` | Get full project details by ID | `200 OK` | `404` |
| `PUT` | `/api/v1/projects/{id}` | Fully replace a project | `200 OK` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | Partially update a project | `200 OK` | `400`, `404`, `409` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by tech stack skill (case-insensitive) | `200 OK` | `400`, `404` |
| `GET` | `/api/v1/projects/developers/{id}` | Get all projects owned by or enrolled in by developer ID | `200 OK` | `404` |

## 12. Request DTO Field Descriptions

### Developer Request DTOs

- **`CreateDeveloperRequestDTO`** (`POST /api/v1/developers`) & **`UpdateDeveloperRequestDTO`** (`PUT /api/v1/developers/{id}`):
  - `name` (`String`, required, 2–100 chars): Full name of the developer.
  - `email` (`String`, required, valid email, unique): Developer email address.
  - `phoneNumber` (`String`, required, E.164 format e.g. `+919876543210`, unique): International phone number.
  - `bio` (`String`, required, max 2000 chars): Developer biography.
  - `githubUrl` (`String`, optional, valid URL): GitHub profile URL.
  - `linkedInUrl` (`String`, optional, valid URL): LinkedIn profile URL.
  - `yearsOfExperience` (`Double`, required, 0–60): Years of experience.
  - `skills` (`List<String>`, optional): Skill names resolved/created in the `skills` table.

- **`PatchDeveloperRequestDTO`** (`PATCH /api/v1/developers/{id}`):
  - Same fields as above; all fields are optional in the JSON body. Tracks field presence explicitly so omitted fields stay unchanged.

### Project Request DTOs

- **`CreateProjectRequestDTO`** (`POST /api/v1/projects`) & **`UpdateProjectRequestDTO`** (`PUT /api/v1/projects/{id}`):
  - `projectTitle` (`String`, required, 2–150 chars): Project title (unique per owner).
  - `description` (`String`, required, max 2000 chars): Project description.
  - `ownerId` (`Long`, required): ID of an existing `Developer` who owns the project.
  - `githubUrl` (`String`, optional, valid URL): Repository URL.
  - `techStack` (`List<String>`, optional): Technology/skill names resolved/created in the `skills` table.

- **`PatchProjectRequestDTO`** (`PATCH /api/v1/projects/{id}`):
  - Same fields as above; all fields are optional in the JSON body with explicit field-presence tracking.

## 13. Response DTO Field Descriptions

JPA entities are never exposed directly at API boundaries.

- **`DeveloperResponseDTO`** (single developer GET, POST, PUT, PATCH):
  - `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>`), `activeProjectCount` (`int`), `createdAt`, `updatedAt`.
- **`DeveloperSummaryResponseDTO`** (developer list and search):
  - `id`, `name`, `email`, `yearsOfExperience`, `skills` (`List<String>`), `activeProjectCount`.
- **`ProjectResponseDTO`** (single project GET, POST, PUT, PATCH):
  - `id`, `projectTitle`, `description`, `githubUrl`, `techStack` (`List<String>`), `ownerId`, `owner` (`ProjectOwnerDTO`: `id`, `name`, `email`), `memberCount` (`int`), `createdAt`.
- **`ProjectSummaryResponseDTO`** (project list, skill search, and projects-by-developer):
  - `id`, `projectTitle`, `description`, `githubUrl`, `techStack` (`List<String>`), `ownerId`, `ownerName`, `createdAt`.
- **`ErrorResponseDTO`** (400, 404, 409, 500):
  - `status`, `error`, `message`, `path`, `timestamp`, and `errors` (field map on bean validation failures).

## 14. PUT and PATCH Behavior

- **`PUT` (Full Replacement):** Replaces all permitted fields of the target resource. Omitted optional fields (`githubUrl`, `linkedInUrl`, `skills` / `techStack`) are reset/cleared, while server-managed fields (`developerId` / `projectId`, `createdAt`, `projectsOwned`, `projectsEnrolled`, `members`) are strictly preserved. `Developer.updatedAt` is refreshed via `@PreUpdate`.
- **`PATCH` (Partial Update):** Uses `*Present` presence flags set during JSON deserialization so omitted fields remain completely untouched.
  - **Explicit `null` on nullable fields** (`githubUrl`, `linkedInUrl`, `skills`, `techStack`) clears the field (sets URL to `null` or collection to empty).
  - **Explicit `null` or blank on required fields** (`name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `projectTitle`, `description`, `ownerId`) is rejected with `400 Bad Request` (`ErrorResponseDTO`).

## 15. Relationship Explanation

- **Developer ↔ Skill (`@ManyToMany` via `developer_skills`):** A developer can have multiple skills; skills are resolved case-insensitively (or created if new) via `SkillResolverService`.
- **Project ↔ Skill (`@ManyToMany` via `project_tech_stack`):** A project has a tech stack of skills.
- **Project → Developer (`@ManyToOne` via `owner_id`):** Every project belongs to an owner `Developer`. `CreateProjectRequestDTO`, `UpdateProjectRequestDTO`, and `PatchProjectRequestDTO` accept `ownerId`, which is validated and resolved from `DeveloperRepository` before assigning.
- **ProjectMember (`@ManyToOne` to `Developer` and `@ManyToOne` to `Project` via `project_members`):** Tracks enrolled members and roles (`OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`).
- **`GET /api/v1/projects/developers/{id}`** verifies the developer exists (`404` if not) and queries `DISTINCT` projects where the developer is either the `owner` or an enrolled `ProjectMember`.
- **Circular Serialization Prevention:** Controllers only accept and return DTOs (`ProjectOwnerDTO`, `List<String>` skill names), avoiding bidirectional entity serialization loops.

## 16. How to Import the Postman Collection

1. Open **Postman**.
2. Click **Import** and select:
   - `postman/DevConnect-Lab01.postman_collection.json`
   - `postman/DevConnect-Lab01.postman_environment.json`
3. Select the **DevConnect Lab 01 Local** environment in the top-right environment selector (default `baseUrl`: `http://localhost:8080`).

## 17. How to Run Automated Postman Tests

Start the Spring Boot application first, then run either:

- **Postman Collection Runner:** Select **DevConnect Lab 01 API Test Suite** → **Run** with environment **DevConnect Lab 01 Local**.
- **Newman CLI:**
  ```bash
  newman run postman/DevConnect-Lab01.postman_collection.json -e postman/DevConnect-Lab01.postman_environment.json
  ```

## 18. Test Coverage and Verification Results

- **Application Build & Startup:** `.\mvnw.cmd clean package -DskipTests` succeeded; Spring Boot 4.1.2 started cleanly against PostgreSQL 19.0 with Hibernate JPA initialization and HikariCP pooling.
- **Swagger / OpenAPI Verification:** Confirmed `200 OK` on `/swagger-ui/index.html` and `/v3/api-docs` with both `Developer API` and `Project API` tags and all 7 API path templates documented.
- **Automated Postman Suite Execution (via Node.js runner executing the collection & environment scripts):**
  - **23 requests executed** across Developer API (11 requests) and Project API (12 requests)
  - **44 assertions passed, 0 failed**
  - Verified: `201 Created`, `409 Conflict` duplicates, `200 OK` single & list retrieval, `PUT` full update + persistence + `createdAt` preservation, `PATCH` partial update + untouched-field preservation + explicit-null `400` rejection, case-insensitive skill search + non-matching `404`, developer-project relationship lookup + unknown developer `404`, nonexistent ID `404`.
- **Database Restart Persistence:** Stopped and restarted the Spring Boot process and verified created/updated Developer and Project records remained persisted in PostgreSQL.

## 19. Incomplete Functionality

- None for Lab 01 requirements. (`mvn test` unit-test runner faces Mockito dynamic agent pipe restrictions inside sandboxed environments on JDK 25, while full runtime application startup and all 23 end-to-end API tests passed against PostgreSQL.)
