# SITA Varsity V1

Standalone training and cyber-awareness service for the SITA employee lifecycle showcase.

## Purpose
SITA Varsity owns learning catalogue, employee course enrolments, progress and completion evidence. HCM remains the employee master. Asset Management remains the asset master. Boomi will orchestrate cross-system events.

## Demo journey
HCM creates EMP10045 -> Boomi assigns SITA Varsity Orientation and Cyber Security Awareness -> Varsity tracks progress -> completion emits a future `COURSE_COMPLETED` integration event -> Boomi updates HCM Employee 360.

## Ports
- Backend: 8083
- Frontend: 4200
- MySQL: `sita_varsity`

## Run
1. Set `DB_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `VARSITY_API_USERNAME`, and `VARSITY_API_PASSWORD` in your local environment (do not commit them). In PowerShell, set them in the same terminal that starts the API; values set in another terminal or in a previous run are not inherited. `VARSITY_API_PASSWORD` must be at least 16 characters.
2. Start MySQL from this folder. In PowerShell, set its credentials in that terminal before running Compose:

   ```powershell
   $env:DB_USERNAME = 'varsity_app'
   $env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host -AsSecureString 'MySQL application password')).Password
   $env:MYSQL_ROOT_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host -AsSecureString 'MySQL root password')).Password
   docker compose up -d mysql
   ```
3. In a second terminal, set the API credentials and database connection values, then start Maven from `sita-varsity-api`:

   ```powershell
   $env:VARSITY_API_USERNAME = 'varsity-demo'
   $env:VARSITY_API_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host -AsSecureString 'Varsity API password (16+ characters)')).Password
   $env:DB_USERNAME = 'varsity_app'
   $env:DB_PASSWORD = Read-Host 'MySQL application password'
   $env:DB_URL = 'jdbc:mysql://localhost:3308/sita_varsity?createDatabaseIfNotExist=true&serverTimezone=Africa/Johannesburg'
   .\mvnw.cmd spring-boot:run
   ```

   Use the same `DB_PASSWORD` that was used when the MySQL container was first created. For a persistent local setup, set these values in your terminal profile or a local secret manager; do not put real credentials in source control.
4. In another terminal, from `frontend`, run `npm install` once and then `npm start`.

The optional standalone Varsity MySQL container is published on host port `3308`; the API can connect to it with `DB_URL=jdbc:mysql://localhost:3308/sita_varsity?createDatabaseIfNotExist=true&serverTimezone=Africa/Johannesburg`. For the existing local MySQL server shown in MySQL Workbench, the API default is `127.0.0.1:3306`; use a MySQL account that can create/use `sita_varsity` and set its password with `DB_PASSWORD`. When using the standalone container, set the configured DB username/password and `DB_URL` in the API environment. For Compose-hosted API containers, connect to `mysql:3306`. The local frontend origin is allowed by default; set `VARSITY_CORS_ALLOWED_ORIGINS` to the deployed portal origin for another environment.

## API
The backend provides a persistent course catalogue and employee enrollment APIs. The frontend and Boomi can use:

- `GET /api/v1/courses` and `GET /api/v1/courses/{id}`
- `POST /api/v1/courses` to add a course; duplicate course codes return `409`
- `PATCH /api/v1/courses/{id}/status?status=ACTIVE|INACTIVE`
- `GET /api/v1/enrollments` and `GET /api/v1/enrollments/{id}`
- `GET /api/v1/enrollments/employee/{employeeNumber}`
- `POST /api/v1/enrollments` with `employeeNumber`, `courseId`, and optional `dueAt` (`YYYY-MM-DD`)
- `PATCH /api/v1/enrollments/{id}/progress?percent=0..100`
- `POST /api/v1/enrollments/{id}/cancel`

Enrollment creation accepts an optional `Idempotency-Key` header. Use one stable key per employee/course assignment (for example, `${eventId}-${courseId}`), since one onboarding event can create multiple enrollments. Repeating a key for the same employee and course returns the recorded enrollment; reusing it for different details returns `409`. An employee can have one enrollment record per course. Re-assigning a cancelled course reopens that record and resets progress while retaining the enrollment ID.

The API requires HTTP Basic authentication for all routes. Configure `VARSITY_API_USERNAME` and `VARSITY_API_PASSWORD` (at least 16 characters) outside source control, and supply `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` through the runtime environment or a secrets manager. Swagger is disabled by default; enable only for an isolated local demo with `VARSITY_SWAGGER_ENABLED=true`.

In a non-production profile, the backend seeds four example courses. It does not seed employee enrollments; assign courses to a real employee number through the Courses page or API.
