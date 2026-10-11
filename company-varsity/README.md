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
Backend: `cd backend && mvn spring-boot:run`
Frontend: `cd frontend && npm install && npm start`

## Key APIs
- GET `/api/v1/courses`
- POST `/api/v1/courses`
- GET `/api/v1/enrollments`
- GET `/api/v1/enrollments/employee/{employeeNumber}`
- POST `/api/v1/enrollments`
- PATCH `/api/v1/enrollments/{id}/progress?percent=100`
- Swagger: `/swagger-ui.html`

Security is intentionally bootstrap-permit-all for the showcase. Production should use SSO/OIDC/JWT and RBAC.
