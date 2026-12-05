# Boomi Configuration Playbook

Practical design guide for configuring the Boomi processes for this repository. Read with the diagrams in `docs/boomi/` and source notes in `BOOMI_INTEGRATION_PROJECT_NOTES.md`.

## Demo purpose and BMC boundary

The showcase is intended to help the HCM team see how Boomi can automate employee onboarding across independently owned systems and bring progress back into the HCM operational view. The `itsm` application in this repository is a **local Remedy-style mock service**: it models service requests, approval/assignment states, fulfillment, and status for the demonstration. It is not BMC software and does not call a BMC environment. That is useful for demonstrating the orchestration pattern without needing BMC credentials or access.

For the demo, label it “ITSM / Remedy simulator” or “Remedy-style demo API” in the HCM presentation. In a real deployment, replace only the ITSM adapter connection/profile/mapping as needed to call the customer’s approved BMC Helix/Remedy API; keep the HCM, Asset Management, Varsity ownership boundaries and Boomi orchestration pattern. Confirm the real BMC request type, authentication, approval lifecycle, status vocabulary, and API contract with the BMC team before promising direct compatibility.

The attached `Employee Lifecycle Management.pdf` reinforces the desired showcase: HCM staff see employee onboarding progress in one operational view while Boomi coordinates requests to ITSM, equipment provisioning, training, and identity/access (future scope). It describes a future status-change demonstration where asset and course completion updates flow back to HCM and can trigger ITSM closure. Current repository code does not yet implement all those event callbacks or identity/access integration; they are demo roadmap items.

## What the repository currently confirms

| Service | Confirmed API route(s) | Port evidence |
|---|---|---|
| HCM | `POST /api/v1/employees`, `POST /api/v1/onboarding`, `GET /api/v1/onboarding/{employeeNumber}/tasks`, `PATCH /api/v1/onboarding/{employeeNumber}/tasks/{taskId}?status=...` | Spring config and README: `8081` |
| ITSM demo service | `POST /api/v1/service-requests`, `GET /api/v1/service-requests/employee/{employeeNumber}`, `PATCH /api/v1/service-requests/{number}/status?status=...` | `8084` (aligned with README; Spring config fixed) |
| Asset Management | `POST /api/v1/assignments`, `GET /api/v1/assignments/employee/{employeeNumber}`, `GET /api/v1/assets` | `8082` |
| SITA Varsity | `GET /api/v1/courses`, `POST /api/v1/enrollments` (employeeNumber/courseId/optional dueAt/Idempotency-Key), `GET /api/v1/enrollments/employee/{employeeNumber}`, `PATCH /api/v1/enrollments/{id}/progress?percent=...` | `8083` |

The confirmed ITSM priority values are `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`. Confirmed HCM task statuses are `PENDING`, `IN_PROGRESS`, `COMPLETED`, `BLOCKED`.

The repository port settings have been aligned to the documented demo layout: HCM 8081, Asset Management 8082, Varsity 8083, and ITSM 8084. The Asset Management frontend now points to Asset Management on 8082. Verify live Swagger and the deployed URLs in each environment before configuring Boomi; ports are deployment settings, not API contracts.

Other integration readiness gaps from repository inspection:

- HCM requires configured API keys/JWT scopes and has a production TLS profile. Asset Management, ITSM, and Varsity require configured HTTP Basic credentials; keep services behind approved network controls and HTTPS in shared environments.
- SITA Varsity now has course and enrollment controllers in `company-varsity/sita-varsity-api`. Its enrollment API accepts employeeNumber, courseId, optional dueAt and optional Idempotency-Key; use `GET /api/v1/courses` to resolve active course IDs. All routes require configured HTTP Basic credentials. Verify the deployed live Swagger before promoting mappings.
- The HCM onboarding creation endpoint creates six tasks but no Boomi trigger, event publisher, or webhook is present in the inspected controller. A process needs a defined trigger mechanism (a Boomi API call after employee creation, or scheduled HCM polling) before production. The current HCM UI creates an employee only; it does not call `POST /api/v1/onboarding`.
- The employee and onboarding APIs are separate: creating an employee does not itself create onboarding. `POST /api/v1/onboarding` requires `employeeNumber` and `targetCompletionDate`.
- The ITSM API is the deliberate local Remedy-style mock for the sales/demo scenario. It creates a service request in its own demo database; it does not create a real BMC Helix/Remedy ticket. The real BMC API connection is a later adapter/configuration step.

## Recommended build sequence

Start in a Boomi development/test environment with synthetic employee data. Build one process at a time:

1. `PROC_HCM_ONBOARDING_START` — create an onboarding record/task list in HCM after employee creation. The current HCM UI creates the employee but does not call onboarding creation. Trigger from a Boomi API after employee creation, or explicitly call the HCM onboarding API from the operator workflow.
2. `PROC_ONBOARDING_TO_ITSM` — create an IT onboarding service request.
3. `PROC_ONBOARDING_TO_ASSET` — create an asset assignment once an `assetId` is selected/reserved.
4. `PROC_ONBOARDING_TO_VARSITY` — create the required course enrollments.
5. `PROC_STATUS_TO_HCM` — update HCM onboarding task states based on downstream outcomes.
6. `PROC_TRAINING_COMPLETE_TO_ITSM` (showcase extension) — after a verified completion event and business rule, update/resolve the mock Remedy-style request and reflect completion in HCM. The source PDF presents this as the narrative finale; the current implementation still needs an event/trigger contract.

Use a single inbound Boomi API with a stable canonical event payload if API Management/listener is available. Otherwise start with a scheduled polling process against HCM's onboarding/task APIs. Don't assume a webhooks/event feed exists: none is defined in current source.

## Testing requirements and acceptance criteria

Run these checks in a non-production environment with synthetic employee records before activating a process. Use the actual target API DTOs, enums, and live OpenAPI/Swagger contracts as the source of truth; examples in this playbook are not substitutes for those contracts.

### Data transformations match the target model

- For every source-to-target map, verify required fields, field types, enum values, date formats, null/optional handling, and identifier preservation against the target system's current request model.
- Exercise representative valid records and boundary cases: missing required values, blank strings, unknown enum values, optional fields omitted, and dates near timezone/day boundaries. Reject or route invalid data to an error path rather than silently coercing it.
- Verify that identifiers and correlation values (especially `employeeNumber` and downstream-generated record IDs) survive the transformation and are available for subsequent status updates and reconciliation.
- Check that the outgoing JSON contains only fields accepted by the target DTO. In particular, do not map the old PDF's illustrative ITSM fields into the current simulator DTO.

### Endpoint responses are logged and auditable

- For every endpoint call, verify that both successful and failed responses leave a durable, searchable audit record tied to the Boomi execution/process ID and `employeeNumber` (and `eventId` where present).
- Record timestamp, endpoint alias, HTTP method, response status, duration, attempt number, outcome, and a sanitized error summary. Retain the response body or selected response fields only where policy permits and where they help reconciliation; capture generated IDs such as `requestNumber`.
- Confirm that retries and timeouts are distinguishable from first attempts and that the audit trail can reconstruct the sequence of calls for one onboarding event.
- Check log access and retention against the environment's audit policy. Never log API keys, bearer tokens, or unnecessary employee personal data. A Boomi process status alone is not sufficient evidence that each endpoint response was auditable.

### Partial failures and rollback/recovery

- Inject a failure after an earlier step succeeds (for example, ITSM succeeds and asset assignment or HCM status update fails). Verify the process records the successful side effect, stops or routes correctly, and can resume or compensate without creating duplicate requests or assignments.
- Test timeout-after-commit separately from a clear rejection; reconcile by querying the target before retrying a non-idempotent POST. Verify idempotency or a documented compensation/reconciliation path for each retried operation.
- For HCM onboarding creation, force a failure partway through creating the onboarding record and its tasks; verify no partial database state remains. For task updates, force a failure during status/progress persistence and verify the task, onboarding percentage/status, and employee status remain consistent.
- A database transaction can roll back writes within one service, but cannot undo a committed write in another service. Cross-system recovery must therefore use idempotency, compensating actions, or a durable retry/reconciliation workflow. HCM onboarding creation and task updates now use database transactions; validate rollback with a failing-write scenario.

Record each case, expected result, observed result, and evidence (sanitized execution/audit references) in the integration test record. See `docs/boomi/04-data-mapping.md` for transformation checks.

### Retry, failure response, and alert tests

- Verify retry policy by error class. Retry transient network/connectivity failures, HTTP `408`, `429` (respect `Retry-After`), and selected `5xx` responses using bounded exponential backoff with jitter. Make retry count and delay environment-configurable.
- Do not retry validation or other permanent `4xx` responses (except `408`/`429`). Do not blindly retry a POST after a timeout: first confirm whether the destination committed the request, then use an idempotency key or lookup/reconciliation. A retry limit must prevent unbounded loops.
- Test the failure path for non-2xx responses, malformed/unexpected response bodies, connection failures, and exhausted retries. Preserve HTTP status, endpoint alias, attempt count, correlation IDs, and a sanitized response/error summary; route the document to a durable retry queue or dead-letter/manual-recovery path with enough context to replay safely.
- Confirm retry and failure records never expose credentials or unnecessary personal data. Keep the original correlation and idempotency keys through retries and recovery.
- Verify alerting for exhausted retries, permanent failures, authentication/configuration failures, dead-letter growth, and sustained endpoint unavailability. Alerts should include process/environment, endpoint alias, severity, time window, correlation or execution reference, failure class, and runbook/owner; exclude secrets and sensitive payloads.
- Deduplicate repeated alerts for the same incident, alert on meaningful thresholds rather than each retry, and confirm recovery/clear notifications or dashboard state. Send alerts through the team's configured Boomi monitoring or approved notification channel; assign an owner and response expectation.

### Canonical trigger contract (recommended new Boomi contract)

This is a proposed contract for Boomi, not an existing repository endpoint:

```json
{
  "eventId": "<stable unique id>",
  "eventType": "ONBOARDING_STARTED",
  "occurredAt": "2026-10-11T09:00:00+02:00",
  "employeeNumber": "EMP10045",
  "targetCompletionDate": "2026-11-02",
  "sourceSystem": "HCM"
}
```

Use `employeeNumber` as the correlation key. Use a persistent idempotency ledger keyed by `eventId` plus process name (or an equivalent durable Boomi mechanism). Do not rely on process memory for duplicate prevention.

## Process configuration: IT onboarding request (Remedy-style simulator)

### Components to create

- **Environment Extensions / Dynamic Process Properties:** environment-specific HCM and ITSM base URLs. Avoid hard-coding host/port into maps.
- **Connection:** HTTP Client / REST Client for the local ITSM Remedy-style simulator (exact component labels vary by Boomi account/runtime). For a real BMC deployment, create a separate environment-specific BMC connection instead of treating the simulator endpoint as a BMC endpoint.
- **Operation:** `POST /api/v1/service-requests`, JSON request, JSON response.
- **Profiles:** canonical onboarding event, ITSM request, ITSM response.
- **Process:** `PROC_ONBOARDING_TO_ITSM`.

### Target request profile from the actual Java request DTO

The current ITSM POST requires these fields:

```json
{
  "employeeNumber": "EMP10045",
  "employeeName": "Alex Mokoena",
  "serviceType": "EMPLOYEE_ONBOARDING",
  "summary": "Prepare IT access and equipment for new employee",
  "priority": "MEDIUM",
  "assignedGroup": "SERVICE_DESK",
  "sourceSystem": "HCM"
}
```

Required: `employeeNumber`, `employeeName`, `serviceType`, `summary`, `priority`, `assignedGroup`. `sourceSystem` is optional and defaults to `HCM`. Priority must match the actual enum in the API. This mapping is a proposal; have the process owner confirm service type, priority, and assignment group values.

### Suggested map

| Canonical/HCM value | ITSM field | Rule |
|---|---|---|
| `employeeNumber` | `employeeNumber` | direct; correlation key |
| `firstName` + space + `lastName` | `employeeName` | concatenate, trim |
| Constant | `serviceType` | `EMPLOYEE_ONBOARDING` if accepted by API |
| Constant/template | `summary` | business-approved text |
| Constant | `priority` | choose a valid enum value; verify enum |
| Constant | `assignedGroup` | select a real configured group; current demo accepts a string |
| Constant `HCM` | `sourceSystem` | direct constant |

HCM employee creation request includes `employeeNumber`, `firstName`, `lastName`, `email`, `jobTitle`, `department`, and `joinDate`; ITSM's actual DTO does not accept email, department, job title, or onboarding date. Do not send fields from the old PDF target example unless the ITSM API contract is changed.

### Response handling

The current simulator controller returns the saved ITSM `ServiceRequest` object, including generated `requestNumber` and `status` (initially `SUBMITTED`). Capture `requestNumber` and correlate it with `employeeNumber`. Do not expect the old illustrative `itsmRequestId` response shape. For a live BMC API, map the BMC-generated request/incident identifier and status fields from its verified response contract.

### Error and duplicate handling

- Validate required canonical fields before the HTTP call.
- Route successful 2xx response to HCM task update / success logging.
- Route non-2xx, timeout, schema error, or invalid enum to an error path; record process execution ID, event ID, employee number, endpoint alias, HTTP status, and a sanitized message.
- The demo ITSM POST generates a new request number on every call and has no idempotency key or duplicate lookup. A retry after a timeout can create a duplicate. For safe retry, first add server-side idempotency (recommended) or implement a lookup-and-reconcile pattern with careful race handling. Until then, do not enable blind automatic POST retries.
- Never put credentials or unnecessary employee personal data in process logs.

### Retry and failure response policy

- Retry only transient failures: connection/timeouts, HTTP `408`, `429` (honor `Retry-After`), and selected `5xx`. Use a bounded exponential backoff with jitter; configure maximum attempts and delay by environment.
- Treat validation and other permanent `4xx` responses as non-retryable. Never blindly retry a non-idempotent create after a timeout; check the destination by correlation key or require server-side idempotency first.
- On permanent failure or exhausted retries, route the event to a durable dead-letter/manual recovery path. Preserve the original event, execution ID, event/idempotency key, employee correlation key, endpoint alias, status, attempt history, and sanitized response details so an operator can reconcile before replay.
- Redact authorization headers, secrets, and unnecessary personal data from failure records. Do not discard a response that may indicate the target committed before the connection failed; reconcile it before retrying.

### Alerting and operational response

- Configure alerts for exhausted retries, permanent request failures, authentication/configuration errors, dead-letter queue growth, and sustained endpoint outages. Use the approved Boomi monitoring or notification channel for the environment.
- Include environment, process, endpoint alias, severity, time window, failure class, sanitized correlation/execution reference, and runbook/owner. Never include tokens or full employee payloads.
- Deduplicate repeated alerts for one incident, set meaningful thresholds for transient failures, and confirm recovery through a resolved alert or dashboard state. Assign a team owner and response expectation for each alert class.

## Asset assignment process

Asset Management currently has `POST /api/v1/assignments` with request fields `assetId`, `employeeNumber`, optional `assignedBy`, optional `notes`. The controller rejects assignment unless the asset is `AVAILABLE` or `RETURNED`, changes it to `ASSIGNED`, and returns the assignment record.

Important: the repository does not expose an allocation-request endpoint that selects equipment based on employee role. First choose a valid `assetId` from `GET /api/v1/assets` or add a reservation/selection API. Do not invent the asset id in the Boomi map. A suggested POST payload is:

```json
{
  "assetId": 1,
  "employeeNumber": "EMP10045",
  "assignedBy": "BOOMI",
  "notes": "HCM onboarding requirement"
}
```

## Varsity enrollment process

Use `GET /api/v1/courses` to select active courses, then `POST /api/v1/enrollments` with `employeeNumber`, `courseId` and optional ISO date `dueAt`. Send a stable `Idempotency-Key` for each employee/course assignment (for example, source `eventId` plus `courseId`), because one onboarding event can create multiple enrollments. On retry with the same employee/course/key, the service returns the prior enrollment; reusing the key for different employee/course data returns `409`. Use `GET /api/v1/enrollments/employee/{employeeNumber}` for reconciliation. Progress updates accept `0..100`; `100` completes the enrollment and creates a certificate reference. Configure Varsity HTTP Basic credentials in a Boomi connection/secret store, never in a process payload. Verify the deployed live Swagger before promoting mappings.

## HCM status synchronization

HCM exposes `PATCH /api/v1/onboarding/{employeeNumber}/tasks/{taskId}?status=...`. The controller requires the task ID to belong to that employee's onboarding; valid status names come from the `TaskStatus` enum. The onboarding endpoint returns task IDs from `GET /api/v1/onboarding/{employeeNumber}/tasks`. Persist a mapping of downstream record IDs/status to HCM task IDs, or query HCM tasks and match on task name/owner. Confirm the status enum and completion rules before mapping. HCM marks onboarding complete and employee `ACTIVE` only when all six tasks are complete.

## Showcase story from the lifecycle PDF

1. Introduce the business problem: a new employee requires IT service, equipment, training, and (future) identity/access work.
2. Create the employee in HCM and start onboarding.
3. Show Boomi validating and routing one employee reference to each owning system.
4. Show the Remedy-style simulator creating a request number and moving through its request lifecycle.
5. Show Asset Management assigning a selected asset and Varsity tracking required learning.
6. Send verified status changes back through Boomi to the corresponding HCM onboarding tasks.
7. Complete the required tasks and show the HCM Employee 360/onboarding view update.

The selling point is the coordinated flow and operational visibility. Be transparent in the demo that the ITSM endpoint is a simulator; the integration pattern is designed to swap to the customer's real BMC API after access and contract details are available.

## Visual artifacts

See `docs/boomi/` for:

- `01-target-architecture.mmd` — system and ownership view.
- `02-onboarding-orchestration.mmd` — end-to-end sequence and status return.
- `03-hcm-to-itsm-process.mmd` — Boomi canvas-level process path, including errors and duplicate guard.
- `04-data-mapping.md` — repository-backed mapping tables and proposed canonical contract.

These diagrams are configuration aids. Verify live API paths, payloads, authentication, unique ports, and network reachability in the target Boomi environment before activation.
