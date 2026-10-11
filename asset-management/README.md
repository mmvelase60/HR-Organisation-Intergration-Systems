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
```bash
cd backend
mvn spring-boot:run
```
Backend: http://localhost:8082
Swagger: http://localhost:8082/swagger-ui.html

## Run frontend
```bash
cd frontend
npm install
npm start
```
Frontend: http://localhost:4200

## Database
Default: `jdbc:mysql://localhost:3306/sita_asset_management`, username `root`, password `root`.

Docker Compose uses host port 3307 for MySQL to avoid common local MySQL conflicts.

## Production hardening later
Replace bootstrap permit-all security with SSO/OIDC or JWT/RBAC, add audit logging, optimistic locking, event publishing, API gateway controls and Boomi-managed integration credentials.
