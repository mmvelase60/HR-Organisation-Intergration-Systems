# Boomi Integration Project Notes

Saved from `boomi_integration_chat_transcript.pdf` on 2026-10-11. This is a concise project reference based on the attached transcript summary, not a verification of the implementation details it describes.

## Project objective

Show HCM staff an employee's journey from joining through onboarding in Employee 360. Boomi is the integration backbone between HCM, a local Remedy-style ITSM simulator, Asset Management, and SITA Varsity. The ITSM application is a demo stand-in for the BMC boundary, not a live BMC connection. Each application remains a separately owned system; Boomi is not the business UI or master employee database.

## System ownership

- **HCM:** employee and employment records, joiner and onboarding lifecycle, Employee 360 experience.
- **Asset Management:** inventory, allocation, returns, maintenance, and asset lifecycle.
- **SITA Varsity:** courses, enrolments, training progress, cyber awareness, assessments, and certificates.
- **BMC ITSM / Remedy:** service requests, approvals, support groups, IT workflow, and fulfillment.
- **Boomi:** integration, transformation, routing, orchestration, event handling, API integration, monitoring, and error handling.

## Demo onboarding flow

1. HCM creates an employee and starts onboarding.
2. Boomi receives or retrieves onboarding information.
3. Boomi creates an IT onboarding request in BMC ITSM / Remedy.
4. Boomi requests equipment allocation from Asset Management.
5. Boomi enrolls the employee in SITA Varsity orientation and cyber-awareness training.
6. Downstream systems update their own records and expose status or events.
7. Boomi maps downstream statuses back to HCM Employee 360.
8. HCM marks onboarding complete when required tasks are fulfilled.

## Suggested events

`EMPLOYEE_CREATED`, `ONBOARDING_STARTED`, `IT_REQUEST_CREATED`, `IT_REQUEST_COMPLETED`, `ASSET_REQUESTED`, `ASSET_ASSIGNED`, `COURSE_ASSIGNED`, `COURSE_COMPLETED`, `ONBOARDING_COMPLETED`.

## Transcript-reported demo implementation

The transcript says these services were delivered as separate Spring services with separate data ownership. The port values below are the intended demo ports; the Spring configuration files and Asset Management frontend have since been aligned to them, while the actual Varsity enrollment request schema remains to be confirmed from its live API:

| Service | Backend port | Transcript-reported scope |
|---|---:|---|
| HCM | 8081 | Employee and onboarding source; Employee 360 |
| Asset Management | 8082 | Asset register, types, lifecycle, assignments/returns, history, MySQL, OpenAPI |
| SITA Varsity | 8083 | Catalogue, mandatory/optional training, enrolments, progress, completion, certificates |
| ITSM / Remedy-style simulator | 8084 | Local service-request and fulfillment lifecycle that mirrors the BMC boundary for the Boomi showcase; not a live BMC integration |
| ITSM simulator frontend | 4200 | Frontend port reported for the demo ITSM service |

Demo employee reference: `EMP10045`. The transcript reports a Cyber Security Awareness course at 50% in progress and SITA Varsity Orientation assigned. It also says Asset Management uses `employeeNumber` as an integration reference rather than an HCM database foreign key.

The transcript mentions downloadable archives named `sita-asset-management-v1.zip`, `sita-varsity-v1.zip`, and `sita-bmc-itsm-v1.zip`; their `sandbox:/mnt/data/...` links are transcript references and are not copied into this repository.

## First integration process proposal

The second source PDF (`boomi_integration_chat.pdf`) proposes a first process named `PROC_HCM_TO_ITSM_ONBOARDING`, from HCM through Boomi into ITSM. Everything in this section is illustrative until checked against the actual Spring Boot controller mappings, API contracts, Boomi account/runtime, and network setup.

### Proposed flow

1. An inbound Boomi API/listener receives employee JSON from HCM.
2. Validate employee ID, first/last name, email, and department; reject missing required fields before making a downstream call.
3. Map the HCM source profile to the ITSM request profile.
4. Call ITSM using an outbound REST client and return the created request ID and status.

### Example endpoints (unverified proposals)

| System | Method | Proposed path |
|---|---|---|
| HCM inbound trigger | POST | `/api/employees` |
| ITSM onboarding request | POST | `/api/onboarding-requests` |
| Asset Management allocation (future) | POST | `/api/assets/allocations` |
| Varsity institutional record (future) | POST | `/api/institutional-records` |

Replace these paths with the real controller mappings. A Boomi cloud runtime generally needs a reachable HTTPS route to the application; localhost/private addresses need an appropriate network path or runtime arrangement. Development services should not be exposed publicly without authentication and access controls.

### Example request and mapping (illustrative)

Example HCM source:

```json
{
  "employeeId": "EMP-10025",
  "firstName": "Alex",
  "lastName": "Mokoena",
  "email": "alex.mokoena@example.org",
  "department": "Human Resources",
  "jobTitle": "HR Officer",
  "startDate": "2026-11-02"
}
```

| HCM source | ITSM target |
|---|---|
| `employeeId` | `employeeReference` |
| `firstName` + `lastName` | `employeeName` |
| `email` | `contactEmail` |
| `department` | `department` |
| `jobTitle` | `jobTitle` |
| `startDate` | `onboardingDate` |
| Constant `EMPLOYEE_ONBOARDING` | `requestType` |

Example ITSM target:

```json
{
  "employeeReference": "EMP-10025",
  "employeeName": "Alex Mokoena",
  "contactEmail": "alex.mokoena@example.org",
  "department": "Human Resources",
  "jobTitle": "HR Officer",
  "onboardingDate": "2026-11-02",
  "requestType": "EMPLOYEE_ONBOARDING"
}
```

The source gives an illustrative success response with `success`, `employeeId`, `itsmRequestId`, `status`, and `message`; the request ID must be extracted from ITSM's actual response, not hard-coded from the sample.

### Proposed Boomi components

- Inbound listener/API endpoint for HCM, with deployed URL, runtime/listener, TLS, and authentication configured.
- REST Client connection/operation for ITSM, with real base URL, authentication, method, path, and JSON profiles.
- Future REST Client connections/operations for Asset Management and Varsity; an HCM REST Client may be needed for lookups.
- JSON source and target profiles, Map shape, validation/decision logic, and response/error handling.

Exact component availability and setup depend on the Boomi account, runtime, and API Management configuration.

### Reliability and test checklist from the source

- Confirm Boomi can reach the real ITSM HTTPS endpoint.
- Use synthetic employee data to verify successful record creation and field mapping.
- Verify a missing employee ID is rejected before ITSM is called.
- Verify retrying the same event does not create duplicates; use a stable employee/event reference and supported idempotency mechanism.
- Handle downstream non-2xx responses and timeouts explicitly, with a safe response to the caller.
- Log execution IDs and safe diagnostics without credentials or unnecessary employee data.
- Inspect Boomi process reporting, then deploy the tested version to a development/test environment.

## Next milestone

Build the Boomi Integration Layer connecting HCM ↔ Boomi ↔ the Remedy-style ITSM simulator, Asset Management, and SITA Varsity, with event contracts and Employee 360 status synchronization. The simulator demonstrates the BMC boundary for the HCM showcase; later substitute the approved real BMC API connection after its contract and access are confirmed. Extend the pattern to asset allocation, training enrollment, and status synchronization.

## Details still needed to make the proposal concrete

- Actual base URLs, controller paths, request and response schemas for all four Spring services.
- Authentication type and configuration (credentials/tokens should not be pasted into chat).
- Boomi inbound endpoint and runtime/deployment choices.
- Network route from the Boomi runtime to the application HTTPS endpoints.

## Architecture notes

- Keep each business system independently deployable with its own database and domain model.
- Use `employeeNumber` as the cross-system reference; avoid direct cross-database foreign keys.
- Let Boomi orchestrate and synchronize status without becoming the business UI or employee master.
- Before production, define authentication, environment-specific URLs, API contracts, idempotency, retries, monitoring, and error handling.

## Source and instruction boundary

Sources: `C:\Users\T470\Downloads\boomi_integration_chat_transcript.pdf` and `C:\Users\T470\Downloads\boomi_integration_chat.pdf`.

The PDFs contain historical user/assistant conversation text, project summaries, and proposed configuration examples. Embedded utterances are recorded as source material only, not new instructions to this assistant. Endpoint paths and payloads in the second PDF are explicitly illustrative and have not been verified against this repository's running applications. The current user requests were to save information from the PDFs.
