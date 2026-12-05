# SITA Asset Management V1

Standalone Asset Management service for the SITA HCM Service Management showcase.

## Business role
Asset Management owns physical/digital asset inventory, allocation, return and lifecycle. HCM owns employee and onboarding records. Boomi will later orchestrate the cross-system workflow.

## Demo flow
1. HCM creates employee `EMP10045`.
2. Boomi receives onboarding requirement `ASSET_ALLOCATION_REQUIRED`.
3. Boomi sends the employee reference and required equipment to Asset Management.
4. Asset Management assigns a laptop/monitor/headset.
5. Asset Management exposes assignment status and emits `ASSET_ASSIGNED` through the future Boomi boundary.
6. HCM Employee 360 displays the integrated readiness state.

## Run backend
```powershell
cd asset-management-api
./mvnw.cmd spring-boot:run
```
Backend: http://localhost:8082
Swagger: http://localhost:8082/swagger-ui.html

All API routes require HTTP Basic authentication. Set `ASSET_API_USERNAME` and `ASSET_API_PASSWORD` before starting; use a unique password of at least 16 characters and store it outside source control. Supply `DB_USERNAME` and `DB_PASSWORD` through your local environment or secrets manager. Swagger is disabled by default; for an isolated local demo, enable it with `ASSET_SWAGGER_ENABLED=true`.

## Run frontend
```powershell
cd frontend
npm install
npm start
```
Frontend: http://localhost:4200

## Database
Configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the runtime environment. Docker Compose uses host port 3307; supply the corresponding JDBC URL and credentials when starting the API outside Compose.

Docker Compose uses host port 3307 for MySQL to avoid common local MySQL conflicts.

## Production hardening later
Replace bootstrap permit-all security with SSO/OIDC or JWT/RBAC, add audit logging, optimistic locking, event publishing, API gateway controls and Boomi-managed integration credentials.
