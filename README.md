# DevConnect API — Spring Boot Lab 01

**Group:** Group B (`DevConnectGroupB`)

## Setup & Database Instructions

1. **PostgreSQL Setup**
   Create a local PostgreSQL database (for example `devconnectB`) and a user with access to it.
2. **Configure Credentials (do not commit passwords)**
   Set the following environment variables before running the application (or create a gitignored `src/main/resources/application-local.properties` and run with `--spring.profiles.active=local`):
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/devconnectB
   export DB_USERNAME=devconnect_b
   export DB_PASSWORD=your_password
   ```
3. **Run the Application**
   ```bash
   ./mvnw spring-boot:run
   ```
   The API starts on `http://localhost:8080`.

---

## Endpoints

### Health
- `GET /health` — Basic health check
- `GET /api/v1/status` — Service status metadata

### Developers (`/api/v1/developers`)
- `POST /api/v1/developers` — Create a developer (`201 Created`, `400 Bad Request`, `404 Not Found` for unknown `skillIds`, `409 Conflict` for duplicate email/phone/GitHub/LinkedIn)
- `GET /api/v1/developers` — List all developers (`200 OK`)
- `GET /api/v1/developers/{id}` — Get developer by ID (`200 OK`, `404 Not Found`)
- `PUT /api/v1/developers/{id}` — Full update of a developer (`200 OK`, `400`, `404`, `409`)
- `PATCH /api/v1/developers/{id}` — Partial update of a developer (`200 OK`, `404`, `409`)
- `GET /api/v1/developers/search?skill={skillName}` — Case-insensitive search for developers by skill name (`200 OK`, `400 Bad Request` if `skill` is blank)

### Projects (`/api/v1/projects`)
- `POST /api/v1/projects` — Create a project (`201 Created`, `400`, `404` for unknown owner/member developer ID, `409` for duplicate title per owner or duplicate member in request)
- `GET /api/v1/projects` — List all projects (`200 OK`)
- `GET /api/v1/projects/{id}` — Get project by ID (`200 OK`, `404 Not Found`)
- `PUT /api/v1/projects/{id}` — Full update of a project (`200 OK`, `400`, `404`, `409`)
- `PATCH /api/v1/projects/{id}` — Partial update of a project (`200 OK`, `404`, `409`)
- `GET /api/v1/projects/search?skill={skillName}` — Case-insensitive search for distinct projects where the owner or any member has the given skill (`200 OK`, `400 Bad Request` if `skill` is blank)
- `GET /api/v1/projects/developer/{developerId}` — List distinct projects owned by or enrolled in by a developer (`200 OK`, `404 Not Found` if developer does not exist)

---

## DTO Contracts & PATCH Semantics

### Developer DTOs
- **Create (`CreateDeveloperRequestDTO`) / Full Update (`UpdateDeveloperRequestDTO`)**
  - Required: `name`, `email`, `phoneNumber`, `bio`
  - Optional: `city`, `yearsOfExperience`, `gitHubUrl`, `linkedInUrl`, `skillIds` (`List<Long>`)
- **Partial Update (`PatchDeveloperRequestDTO`)**
  - Same mutable fields, all optional.
  - **PATCH `null` / omitted field behavior:** Any omitted or explicit `null` field is left unchanged on the existing entity. Passing a non-null `skillIds` list replaces the developer's skills with the resolved list.
- **Response (`DeveloperResponseDTO`)**
  - `developerId`, `name`, `email`, `phoneNumber`, `bio`, `city`, `gitHubUrl`, `linkedInUrl`, `yearsOfExperience`, `skills` (`SkillSummaryDTO`: `skillId`, `name`, `category`), `createdAt`, `updatedAt`.

### Project DTOs
- **Create (`CreateProjectRequestDTO`)**
  - Required: `title`, `description`, `ownerId`
  - Optional: `status` (defaults to `OPEN`), `members` (`List<ProjectMemberRequestDTO>` with `developerId` and optional `memberRole`, defaulting to `CONTRIBUTOR`)
- **Full Update (`UpdateProjectRequestDTO`)**
  - Required: `title`, `description`, `status`, `ownerId`
  - Optional: `members` (replaces project members)
- **Partial Update (`PatchProjectRequestDTO`)**
  - Same mutable fields, all optional.
  - **PATCH `null` / omitted field behavior:** Any omitted or explicit `null` field is left unchanged on the existing entity. Passing a non-null `members` list replaces the project's members.
- **Response (`ProjectResponseDTO`)**
  - `projectId`, `title`, `description`, `status`, `owner` (`DeveloperSummaryDTO`: `developerId`, `name`, `email`), `members` (`ProjectMemberSummaryDTO`: `developerId`, `developerName`, `developerEmail`, `memberRole`, `joinedAt`), `createdAt`, `updatedAt`.

---

## Verification & Checks

- Compiled and tested with `./mvnw test` / `./mvnw spring-boot:run`.
- Postman collection included in `DevConnect-Lab01.postman_collection.json` covering CRUD, `PUT`, `PATCH`, skill search, projects by developer ID, unknown IDs (`404`), and conflict cases (`409`).
