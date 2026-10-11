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

Set database credentials and at least one authentication method outside source control before starting the API. The API accepts provider-issued OAuth 2.0 JWT bearer tokens when configured, plus optional read-only and read/write API keys for migration or local integrations. Read access requires `HCM_READ`; write operations require `HCM_WRITE`.

```powershell
$env:DB_USERNAME = "hcm_app"
$env:DB_PASSWORD = "<database-secret>"
$env:HCM_READ_KEY = "<unique-read-key>"
$env:HCM_WRITE_KEY = "<different-unique-write-key>"
$env:HCM_CORS_ALLOWED_ORIGINS = "http://localhost:4200"
$env:HCM_DEMO_DATA_ENABLED = "true" # optional, local demo only
.\mvnw.cmd spring-boot:run
```

For a demo, generate keys with a password manager or a secure random generator (at least 32 random bytes). Do not place keys in frontend JavaScript or commit them to the repository. The frontend is a public client and cannot safely keep a shared API key; route browser traffic through an authenticated backend-for-frontend or identity provider.

The API listens on `http://localhost:8081` for local development. Send either `Authorization: Bearer <access-token>` or `X-API-Key: <key>` on every `/api/v1/**` request. Only `OPTIONS` preflight requests are unauthenticated. For local OAuth validation, set `HCM_OAUTH_ENABLED=true`, `HCM_OAUTH_ISSUER_URI`, `HCM_OAUTH_JWKS_URI`, and `HCM_OAUTH_AUDIENCE`. Issuer and JWKS URLs must use HTTPS. JWT signatures are restricted to RS256; the issuer, audience, and normal time claims are validated. The token's `scope` claim must contain `HCM_READ` for reads or `HCM_WRITE` for writes.

Register Boomi or another confidential service as an OAuth client with your organization's identity provider. Have that client obtain a short-lived access token using the provider's client-credentials flow, requesting `HCM_READ` or `HCM_WRITE`, then call HCM using the bearer header. Token and client-secret endpoints are provider-specific; HCM validates tokens and does not issue them. Keep the client secret in the caller's secrets manager. OpenAPI and Swagger UI are disabled by default. For local development only, set `HCM_SWAGGER_ENABLED=true` before starting the API; this exposes the API documentation while enabled so Swagger UI can load. The API operations remain protected. In Swagger UI, click **Authorize** and enter the read or write API key (including the `base64:` prefix if that is how it is configured), or a bearer token. Do not enable Swagger in production; the `prod` profile keeps it disabled.

```powershell
$env:HCM_SWAGGER_ENABLED = "true"
```

For production, set `SPRING_PROFILES_ACTIVE=prod` and provide `TLS_KEY_STORE`, `TLS_KEY_STORE_PASSWORD`, `HCM_CORS_ALLOWED_ORIGINS`, `HCM_OAUTH_ISSUER_URI`, `HCM_OAUTH_JWKS_URI`, `HCM_OAUTH_AUDIENCE`, and database credentials through a secrets manager. The `prod` profile requires OAuth JWT validation and the keystore, enables HTTPS, disables Swagger and demo seeding, and permits only TLS 1.2 and TLS 1.3. API keys are optional in production and can be omitted once OAuth clients are ready. The application uses Tomcat's native forwarded-header handling, which only trusts its internal proxy address ranges by default. If your reverse proxy uses another address range, configure Tomcat's trusted proxy addresses explicitly and restrict network access to the proxy. Alternatively, terminate HTTPS at a trusted edge proxy and protect proxy-to-service traffic with TLS across a private network.

For a non-production deployment profile, set `HCM_REQUIRE_HTTPS=true` to require secure requests. When TLS terminates at a proxy, configure forwarded headers only for traffic from that trusted proxy; do not accept forwarded protocol headers directly from untrusted clients.

## Important
Database credentials, API keys, OAuth client secrets, and TLS private key material are not stored in application configuration or source control. Generated demo data is disabled by default; only enable it in an isolated local/demo database. Use separate read and write scopes, short-lived tokens, and restrict CORS to the deployed frontend origin. OAuth client credentials are for confidential service callers; production browser access should use an authenticated backend-for-frontend or an organization identity provider's user sign-in flow.
