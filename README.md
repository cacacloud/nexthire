# NextHire — Recruitment Management System

NextHire is an HR-focused recruitment management application.

## Technology
- Backend: Java 21, Spring Boot, Spring Data JPA, Spring Security, JWT
- Database: MySQL
- Frontend migration target: Angular (the current `frontend/` folder is still the original Vue app and will be replaced in the next phase)

## Backend setup
1. Create a MySQL database named `nexthire` (or let the JDBC URL create it if the MySQL user has permission).
2. Set environment variables:
   - `DB_URL=jdbc:mysql://localhost:3306/nexthire?createDatabaseIfNotExist=true`
   - `DB_USERNAME=root`
   - `DB_PASSWORD=your_mysql_password`
   - `JWT_SECRET=a_random_secret_at_least_32_bytes_long`
   - `CORS_ALLOWED_ORIGINS=http://localhost:4200`
3. Run `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

The JPA setting `ddl-auto=update` creates/updates the schema during development. For production, use database migrations instead.

## Authentication
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me` (Bearer token required)

## Recruitment API (Bearer token required)
- `GET, POST /api/companies`
- `GET, POST /api/jobs`
- `GET, PUT, DELETE /api/jobs/{id}`
- `GET, POST /api/candidates`
- `PUT, DELETE /api/candidates/{id}`
- `GET, POST /api/recruitment-applications`
- `PATCH /api/recruitment-applications/{id}/status`
- `GET, POST /api/interviews`
- `PATCH /api/interviews/{id}/status`
- `GET /api/dashboard/summary`

### Initial workflow
1. Register an HR account and log in to obtain a JWT.
2. Create a company.
3. Create a job using the returned `companyId`.
4. Create candidate records.
5. Create recruitment applications using `jobId` and `candidateId`.
6. Move application status through `APPLIED`, `SCREENING`, `INTERVIEW`, `ACCEPTED`, or `REJECTED`.
7. Schedule and update interviews.

## Notes
- Candidate records are currently shared within this single-tenant HR project; company/job/application records are scoped to the authenticated HR account.
- The existing Vue frontend has intentionally been kept for reference. Angular migration is a separate next step.
- Do not commit real database passwords or production JWT secrets.
