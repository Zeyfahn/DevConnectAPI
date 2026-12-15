# DevConnect API — Lab 01 (Group B)

**Group:** Group B  
**Starter Repository:** `github.com/ayushsharmasst/DevConnectGroupB`  
**Stack:** Java 17, Spring Boot 4.1.2, Spring Web MVC, Spring Data JPA (Hibernate), PostgreSQL, Bean Validation

---

## 1. Setup & Database Configuration

1. **Create the local PostgreSQL database and user:**
   ```sql
   CREATE DATABASE devconnectB;
   CREATE USER devconnect_b WITH PASSWORD 'your_local_password_here';
   GRANT ALL PRIVILEGES ON DATABASE devconnectB TO devconnect_b;
   ```
   *(If using PostgreSQL 15+, also grant schema privileges on `public` inside `devconnectB`: `GRANT ALL ON SCHEMA public TO devconnect_b;`)*

2. **Provide credentials locally (never commit passwords):**
   - **Option A (`application-local.properties`):** Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` (gitignored) and set your password.
   - **Option B (Environment variables):**
     ```powershell
     $env:DB_URL="jdbc:postgresql://localhost:5432/devconnectB"
     $env:DB_USERNAME="devconnect_b"
     $env:DB_PASSWORD="your_local_password_here"
     ```

3. **Run the application:**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

---

## 2. Endpoint List

### Health & Status
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `GET` | `/health` | Basic health check | `200 OK` |
| `GET` | `/api/v1/status` | Service status JSON | `200 OK` |

### Skills (`/api/v1/skills`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/skills` | Create a skill | `201 Created`, `409 Conflict`, `400 Bad Request` |
| `GET` | `/api/v1/skills` | List all skills | `200 OK` |

### Developers (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create developer profile | `201 Created`, `409 Conflict`, `404 Not Found`, `400 Bad Request` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of developer profile | `200 OK`, `404 Not Found`, `409 Conflict`, `400 Bad Request` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer profile | `200 OK`, `404 Not Found`, `409 Conflict`, `400 Bad Request` |
| `GET` | `/api/v1/developers/search` | Search by `?skill=...` and/or `?name=...` | `200 OK` |
| `GET` | `/api/v1/developers/{id}/projects` | Retrieve projects owned or joined by developer | `200 OK`, `404 Not Found` |
| `DELETE` | `/api/v1/developers/{id}` | Delete developer profile | `204 No Content`, `404 Not Found` |

### Projects (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create project (resolves `ownerId` and optional `memberIds`) | `201 Created`, `404 Not Found`, `409 Conflict`, `400 Bad Request` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | Retrieve project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement of project and member list | `200 OK`, `404 Not Found`, `409 Conflict`, `400 Bad Request` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of project | `200 OK`, `404 Not Found`, `409 Conflict`, `400 Bad Request` |
| `GET` | `/api/v1/projects/search` | Search projects by `?skill=...` (owner/member skills) and optional `?status=...` | `200 OK` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Retrieve projects owned or joined by developer | `200 OK`, `404 Not Found` |
| `DELETE` | `/api/v1/projects/{id}` | Delete project | `204 No Content`, `404 Not Found` |

---

## 3. Request & Response DTO Contracts

### Server-Controlled & Relationship Rules
- `id`, `createdAt`, `updatedAt`, and `joinedAt` are server-controlled (`@GeneratedValue`, `@PrePersist`, `@PreUpdate`) and excluded from request DTOs; `id` and `createdAt` are preserved across `PUT` and `PATCH`.
- Persistence entities (`Developer`, `Project`, `ProjectMember`, `Skill`) are never accepted or returned directly at controller boundaries.
- Relationships in requests are passed by ID (`skillIds`, `ownerId`, `memberIds`) and resolved via repositories.
- Responses represent related records using flattened skill names (`List<String>`) and bounded summary DTOs (`DeveloperSummaryDTO`, `MemberSummaryDTO`) to avoid nested or recursive entity graphs.

### PUT vs PATCH Semantics
- **Full Update (`PUT`):** Uses `UpdateDeveloperRequestDTO` / `UpdateProjectRequestDTO`. All required fields must be provided. Optional fields (`city`, `gitHubUrl`, `linkedInUrl`, `skillIds`, `memberIds`) replace existing values (omitted optional fields become `null` / empty). On `Project` PUT, `ownerId` remains assigned as `OWNER` and `memberIds` replaces contributor memberships.
- **Partial Update (`PATCH`):** Uses `PatchDeveloperRequestDTO` / `PatchProjectRequestDTO`. All fields are optional. Omitted fields remain unchanged. **Explicit `null` handling:** explicit `null` values in PATCH payloads are treated the same as omitted fields (existing values remain unchanged so non-nullable database columns are never corrupted); use `PUT` to clear optional fields.

### Developer DTO Fields
- **Create / Update (`CreateDeveloperRequestDTO`, `UpdateDeveloperRequestDTO`):**
  - `name` (required, 2–100 chars)
  - `email` (required, valid email, unique)
  - `phoneNumber` (required, 7–20 phone chars, unique)
  - `bio` (required, max 2000 chars)
  - `city` (optional, max 100 chars)
  - `yearsOfExperience` (required, 0–60)
  - `gitHubUrl` (optional, max 255 chars, unique when present)
  - `linkedInUrl` (optional, max 255 chars, unique when present)
  - `skillIds` (optional `List<Long>`, resolved against `skills`)
- **Patch (`PatchDeveloperRequestDTO`):** Same fields, all optional.
- **Response (`DeveloperResponseDTO`):** `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>`), `createdAt`, `updatedAt`.

### Project DTO Fields
- **Create (`CreateProjectRequestDTO`):**
  - `title` (required, 3–200 chars, unique per owner)
  - `description` (required, max 2000 chars)
  - `status` (optional `ProjectStatus`: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`; defaults to `OPEN`)
  - `ownerId` (required `Long`, resolved from `developers`)
  - `memberIds` (optional `List<Long>`, resolved from `developers` as `CONTRIBUTOR`; owner is automatically included as `OWNER`)
- **Update (`UpdateProjectRequestDTO`):** `title`, `description`, `status`, `ownerId` (all required), `memberIds` (optional).
- **Patch (`PatchProjectRequestDTO`):** Same fields, all optional.
- **Response (`ProjectResponseDTO`):** `id`, `title`, `description`, `status`, `owner` (`DeveloperSummaryDTO`: `id`, `name`, `email`), `members` (`List<MemberSummaryDTO>`: `developerId`, `developerName`, `role`, `joinedAt`), `memberCount`, `createdAt`, `updatedAt`.

### Skill DTO Fields
- **Create (`CreateSkillRequestDTO`):** `name` (required), `category` (required).
- **Response (`SkillResponseDTO`):** `id`, `name`, `category`.

---

## 4. Postman Collection & Verification Performed

- **Postman Collection:** [DevConnect_Lab01_Postman_Collection.json](./DevConnect_Lab01_Postman_Collection.json) covers Skills, Developers, Projects, PUT/PATCH updates, skill searches (matching and non-matching), projects-by-developer lookup, unknown IDs (`404`), and duplicate conflicts (`409`).
- **Automated Checks Executed:**
  - `./mvnw.cmd -o test-compile` — compiled all 35 main Java source files cleanly.
  - `./mvnw.cmd test -Dtest=DeveloperServiceImplTest,ProjectServiceImplTest,ControllerContractsTest` — **17/17 tests passed** (0 failures, 0 errors, 0 skipped), verifying service logic, PUT vs PATCH behavior, relationship ID resolution, duplicate/not-found handling, and MockMvc DTO JSON contracts without nested entity exposure.
- **Incomplete / Pending Local Verification:**
  - Live PostgreSQL startup, Hibernate schema creation/persistence across restarts, and Postman requests against a running server were **not** executed here because PostgreSQL is not installed or running on this machine (`localhost:5432` unavailable), and `DevConnectApplicationTests` (`@SpringBootTest`) requires a live PostgreSQL instance to pass.
  - Repository creation and `git push` to your personal GitHub repository remain to be run once you create your own GitHub repo and verify against local PostgreSQL.
