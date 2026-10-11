# SITA ITSM / Remedy-Style Simulator V1

Standalone mock service-management boundary for the SITA employee lifecycle showcase. This is a locally hosted demo API that mirrors the BMC Remedy/Helix request lifecycle; it is not BMC software and does not connect to a live Remedy environment.

## Purpose
Models the BMC ITSM / Remedy side of employee onboarding: service requests, approval state, assignment, fulfillment and resolution. It intentionally references employees using `employeeNumber` rather than sharing the HCM database. In the HCM showcase, Boomi calls this simulator to demonstrate the integration pattern.

## Demo flow
HCM creates EMP10045 -> Boomi creates an IT onboarding request in this simulator -> Service Desk demo user fulfills it -> Boomi sends the status to HCM Employee 360. The completion event/callback is future integration work.

## Backend
Spring Boot 3.5.6 / Java 21 / H2 demo database / port 8084.

Run: `cd backend && mvn spring-boot:run`

Swagger: `http://localhost:8084/swagger-ui.html`

## Frontend
Angular 20 / port 4200.

Run: `cd frontend && npm install && npm start`

## Production direction
For a live deployment, secure with SSO/OIDC + RBAC and add a separate Boomi connection to the organization's approved BMC Helix/Remedy API. Keep this simulator for demos; do not present its endpoint as a live BMC API.
