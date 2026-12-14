# DevConnect API — Spring Boot Lab 01

**Student:** Kavin  
**Group:** Group B (`DevConnectGroupB`)

## About the Project

DevConnect is a Spring Boot REST API for managing developer profiles, technical skills, and collaborative projects. Developers can register profiles with their skills, create projects, assign team members with roles (`OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`), and search for developers or projects by skill.

The application follows a layered architecture (`controller` → `service` → `mapper` → `repository` → `model`) and uses dedicated request/response DTOs at every controller boundary so persistence entities are never exposed directly in API payloads.

---

## Setup & Database Instructions

### Prerequisites
- Java 17+
- Maven Wrapper (`./mvnw`, included in the repository)
- PostgreSQL (for local runtime)

### 1. Create the Local PostgreSQL Database
Start PostgreSQL and create a database (for example `devconnectB`) and a user with permissions on it:
```sql
CREATE DATABASE devconnectB;
CREATE USER devconnect_b WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE devconnectB TO devconnect_b;
```

### 2. Configure Database Credentials
Credentials are not committed to the repository. Set them using environment variables before starting the app:
```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnectB
export DB_USERNAME=devconnect_b
export DB_PASSWORD=your_password
```
*(Alternatively, create a gitignored `src/main/resources/application-local.properties` file and run with `--spring.profiles.active=local`.)*

### 3. Run the Application
```bash
./mvnw spring-boot:run
```
The server starts on `http://localhost:8080`.

---

## API Endpoints

### Health & Status
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Basic health check | `200 OK` |
| `GET` | `/api/v1/status` | Service name, status, version, timestamp | `200 OK` |

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | Create a new developer profile | `201 Created`, `400 Bad Request`, `404 Not Found` (unknown `skillIds`), `409 Conflict` (duplicate email/phone/GitHub/LinkedIn) |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Get a developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full update of a developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer | `200 OK`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill={name}` | Case-insensitive search for developers by skill name | `200 OK`, `400 Bad Request` (blank `skill`) |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | Create a new project with owner and optional members | `201 Created`, `400 Bad Request`, `404 Not Found` (unknown owner/member ID), `409 Conflict` (duplicate title for same owner or duplicate member ID) |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | Get a project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full update of a project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of a project | `200 OK`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects/search?skill={name}` | Case-insensitive search for distinct projects where the owner or any member has the given skill | `200 OK`, `400 Bad Request` (blank `skill`) |
| `GET` | `/api/v1/projects/developer/{developerId}` | List distinct projects owned by or enrolled in by a developer | `200 OK`, `404 Not Found` (unknown developer ID) |

---

## Request & Response Field Descriptions

### Developer DTOs

**Create (`CreateDeveloperRequestDTO`) & Full Update (`UpdateDeveloperRequestDTO`)**
- `name` (`String`, **required**): Developer's full name.
- `email` (`String`, **required**, unique): Developer's email address.
- `phoneNumber` (`String`, **required**, unique): Developer's phone number.
- `bio` (`String`, **required**): Short developer biography.
- `city` (`String`, optional): City of residence.
- `yearsOfExperience` (`Double`, optional): Years of experience.
- `gitHubUrl` (`String`, optional, unique): GitHub handle or URL.
- `linkedInUrl` (`String`, optional, unique): LinkedIn profile URL.
- `skillIds` (`List<Long>`, optional): IDs of existing `Skill` records to associate with the developer.

**Partial Update (`PatchDeveloperRequestDTO`)**
- Accepts the same fields as above, all optional.
- **Null / Omitted Field Handling:** Any omitted field or explicit `null` value leaves the existing value unchanged. Providing a non-null `skillIds` list replaces the developer's skill list with the resolved skills.

**Response (`DeveloperResponseDTO`)**
- `developerId` (`Long`, server-generated)
- `name`, `email`, `phoneNumber`, `bio`, `city`, `gitHubUrl`, `linkedInUrl`, `yearsOfExperience`
- `skills` (`List<SkillSummaryDTO>`): Bounded skill objects containing `skillId`, `name`, and `category`.
- `createdAt`, `updatedAt` (`LocalDateTime`, server-managed)

---

### Project DTOs

**Create (`CreateProjectRequestDTO`) & Full Update (`UpdateProjectRequestDTO`)**
- `title` (`String`, **required**): Project title (unique per owner).
- `description` (`String`, **required**): Project description.
- `status` (`ProjectStatus`: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`): Optional on `POST` (defaults to `OPEN`); **required** on `PUT`.
- `ownerId` (`Long`, **required**): ID of an existing `Developer` who owns the project.
- `members` (`List<ProjectMemberRequestDTO>`, optional): List of `{ developerId (Long, required), memberRole (MemberRole, optional, defaults to CONTRIBUTOR) }`.

**Partial Update (`PatchProjectRequestDTO`)**
- Accepts the same fields as above, all optional.
- **Null / Omitted Field Handling:** Any omitted field or explicit `null` value leaves the existing value unchanged. Providing a non-null `members` list replaces the project's member list.

**Response (`ProjectResponseDTO`)**
- `projectId` (`Long`, server-generated)
- `title`, `description`, `status`
- `owner` (`DeveloperSummaryDTO`): Bounded summary containing `developerId`, `name`, `email`.
- `members` (`List<ProjectMemberSummaryDTO>`): Bounded list containing `developerId`, `developerName`, `developerEmail`, `memberRole`, `joinedAt`.
- `createdAt`, `updatedAt` (`LocalDateTime`, server-managed)

---

## Checks Performed & Notes

- **Automated Integration Tests (`./mvnw test`):**
  - Executed `DevConnectApplicationTests` and `DevConnectApiIntegrationTests` (2/2 tests passing) using MockMvc + H2 in PostgreSQL compatibility mode.
  - Verified: creating developers and projects, listing records, retrieving by ID, `PUT` full replacement, `PATCH` partial updates (confirming untouched fields remain unchanged), matching and non-matching skill searches, projects by developer ID without duplicates, `404 Not Found` on unknown IDs, and `409 Conflict` on duplicate records.
- **Postman Collection:**
  - Included [DevConnect-Lab01.postman_collection.json](./DevConnect-Lab01.postman_collection.json) with requests for all Developer and Project endpoints, including `404` and `409` checks.
- **Incomplete / Pending Items:**
  - All required Developer and Project endpoints, DTOs, mappers, services, and repositories are implemented.
  - Note: Local `postgresql.service` was inactive during automated test runs, so live PostgreSQL persistence across an app restart should be verified locally once PostgreSQL is started and configured with the environment variables above.
