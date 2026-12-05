# SITA HCM Service Management

First release of the SITA Employee Lifecycle showcase.

## Business purpose
HCM staff monitor employee joining, onboarding, employee records and Employee 360 from one operational portal. Boomi will later integrate this system with Asset Management, SITA Varsity and BMC ITSM/Remedy.

## V1 scope
- Employee records
- Joiners
- Onboarding record
- Onboarding checklist
- Employee lifecycle status
- Dashboard summary
- REST API contracts designed for Boomi

## Planned integration events
- EMPLOYEE_CREATED
- ONBOARDING_STARTED
- IT_REQUEST_CREATED
- IT_REQUEST_COMPLETED
- ASSET_REQUESTED
- ASSET_ASSIGNED
- COURSE_ASSIGNED
- COURSE_COMPLETED
- ONBOARDING_COMPLETED

## Run MySQL
`docker compose up -d`

## Configure the HCM API

Set database credentials, a JWT signing secret, and an initial administrator account outside source control before starting the API. Users sign in with the login page or `POST /api/v1/auth/login`; the API returns a short-lived signed JWT. Read-only and read/write API keys remain available as optional credentials for service integrations. Read access requires `HCM_READ`; write operations require `HCM_WRITE`.

```powershell
$env:DB_USERNAME = "hcm_app"
$env:DB_PASSWORD = "<database-secret>"
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$jwtBytes = New-Object byte[] 32
$rng.GetBytes($jwtBytes)
$env:HCM_JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
$rng.Dispose()
$env:HCM_BOOTSTRAP_USERNAME = "hcm-admin"
$env:HCM_BOOTSTRAP_PASSWORD = "<unique-password-of-at-least-12-characters>"
# Optional API keys for trusted service-to-service integrations:
$env:HCM_READ_KEY = "<unique-read-key-of-at-least-32-characters>"
$env:HCM_WRITE_KEY = "<different-write-key-of-at-least-32-characters>"
$env:HCM_CORS_ALLOWED_ORIGINS = "http://localhost:4200"
$env:HCM_DEMO_DATA_ENABLED = "true" # optional, local demo only
Set-Location .\hcm-api
.\mvnw.cmd spring-boot:run
```

The bootstrap account is created only if its username is not already present; its password is stored as a BCrypt hash. There is no public registration endpoint. Keep the JWT signing secret and bootstrap password in environment variables or a secrets manager, and do not commit them. The JWT secret must decode from Base64 to at least 32 random bytes. The frontend keeps the short-lived JWT in tab-scoped session storage and clears it on sign-out.

The API listens on `http://localhost:8081` for local development. Sign in using the portal or send `POST /api/v1/auth/login` a JSON body such as `{"username":"hcm-admin","password":"<your-password>"}`. The response contains a JWT and its expiry. Send it as `Authorization: Bearer <JWT>` on protected API requests. JWTs use HS256 and validate signature, issuer, audience, and expiry; the token's scope claim contains `HCM_READ` and, for administrators, `HCM_WRITE`. Optional API keys can also be sent in `X-API-Key`. The JWT expires after 30 minutes by default; signing out clears the browser's local session, and expired tokens must be replaced by signing in again.

For Boomi or other trusted service callers, use an optional API key stored in the caller's secrets manager. OpenAPI and Swagger UI are disabled by default. For local development only, set `HCM_SWAGGER_ENABLED=true` before starting the API; this exposes the API documentation while enabled so Swagger UI can load. The API operations remain protected. In Swagger UI, click **Authorize** and enter the read or write API key, or sign in first and paste the JWT returned by the login endpoint. Do not enable Swagger in production; the `prod` profile keeps it disabled.

```powershell
$env:HCM_SWAGGER_ENABLED = "true"
```

For production, set `SPRING_PROFILES_ACTIVE=prod` and provide `TLS_KEY_STORE`, `TLS_KEY_STORE_PASSWORD`, `HCM_JWT_SECRET`, `HCM_CORS_ALLOWED_ORIGINS`, and database credentials through a secrets manager. Set a strong bootstrap administrator credential for first-time account creation, then manage password changes under your account lifecycle process. The `prod` profile requires the JWT signing secret and keystore, enables HTTPS, disables Swagger and demo seeding, and permits only TLS 1.2 and TLS 1.3. API keys are optional for service integrations. The application uses Tomcat's native forwarded-header handling, which only trusts its internal proxy address ranges by default. If your reverse proxy uses another address range, configure Tomcat's trusted proxy addresses explicitly and restrict network access to the proxy. Alternatively, terminate HTTPS at a trusted edge proxy and protect proxy-to-service traffic with TLS across a private network.

For a non-production deployment profile, set `HCM_REQUIRE_HTTPS=true` to require secure requests. When TLS terminates at a proxy, configure forwarded headers only for traffic from that trusted proxy; do not accept forwarded protocol headers directly from untrusted clients.

## Important
Database credentials, API keys, JWT signing secrets, bootstrap passwords, and TLS private key material are not stored in application configuration or source control. Generated demo data is disabled by default; only enable it in an isolated local/demo database. Use separate read and write scopes, short-lived JWTs, and restrict CORS to the deployed frontend origin.
