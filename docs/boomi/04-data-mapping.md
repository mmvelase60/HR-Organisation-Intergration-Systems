# Data Mapping Guide

## Repository-backed endpoints

| Service | Verb + path | Required / relevant details |
|---|---|---|
| HCM employee | `POST /api/v1/employees` | `employeeNumber`, `firstName`, `lastName`, `email`, `jobTitle`, `department`, `joinDate` required; dates are ISO `YYYY-MM-DD` |
| HCM onboarding | `POST /api/v1/onboarding` | `employeeNumber`, `targetCompletionDate`; employee must already exist; duplicate onboarding rejected |
| HCM tasks | `GET /api/v1/onboarding/{employeeNumber}/tasks` | Read task IDs/statuses before patching |
| HCM task update | `PATCH /api/v1/onboarding/{employeeNumber}/tasks/{taskId}?status=...` | Task ID must belong to employee; status enum must be confirmed |
| ITSM create request | `POST /api/v1/service-requests` | See request mapping below; returns service request including generated `requestNumber` |
| ITSM requests by employee | `GET /api/v1/service-requests/employee/{employeeNumber}` | Useful for reconciliation; no idempotency guarantee |
| Asset assignment | `POST /api/v1/assignments` | `assetId` and `employeeNumber` required; selected asset must be AVAILABLE or RETURNED |
| Asset assignments by employee | `GET /api/v1/assignments/employee/{employeeNumber}` | Query current/history assignments |
| Varsity enrollment | `POST /api/v1/enrollments` | README documents route, request schema must come from live Swagger |

## Proposed canonical event to ITSM mapping

Trigger contract below is proposed for the Boomi boundary. It is not currently an HCM event endpoint.

| Canonical/source value | ITSM target | Conversion |
|---|---|---|
| `employeeNumber` | `employeeNumber` | Direct; preserve as correlation key |
| `firstName` + `lastName` | `employeeName` | Join with one space and trim |
| Constant `EMPLOYEE_ONBOARDING` | `serviceType` | Confirm accepted business value |
| Constant/template | `summary` | Use approved onboarding summary |
| Constant `MEDIUM` (example only) | `priority` | Confirm exact Java enum values |
| Constant `SERVICE_DESK` (example only) | `assignedGroup` | Confirm actual support group |
| Constant `HCM` | `sourceSystem` | Optional; API defaults to HCM |

Example request based on actual `ServiceRequestRequest` fields:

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

The old PDF's `employeeReference`, `contactEmail`, `department`, `jobTitle`, `onboardingDate`, `requestType` and `itsmRequestId` names do not match the current ITSM DTO/response. Use the live service schema.

## Transformation test requirements

For each mapping, test the transformed payload against the target system's current DTO/OpenAPI schema. Verify required fields, types, enum spellings, ISO date handling, optional/null behavior, and preservation of `employeeNumber` and downstream record IDs. Include valid records and invalid/boundary cases such as missing values, unknown enum values, blank strings, and dates near timezone boundaries. Invalid values must be rejected or sent to an error path instead of silently converted. Assert that the outbound payload contains only fields accepted by the target model; do not rely on illustrative fields from the lifecycle PDF.

For every endpoint call, verify a durable audit entry links the Boomi execution ID, endpoint alias, method, timestamp, attempt, outcome/status, duration, and `employeeNumber` (plus `eventId` when available). Capture response identifiers needed for reconciliation, and retain response details only as allowed by policy. Confirm that success, non-2xx, timeout, and retry outcomes are distinguishable. Redact API keys, bearer tokens, and unnecessary employee personal data from logs.

For partial failures, test a downstream failure after a prior endpoint has committed. Verify the process can resume, reconcile, or compensate without duplicate creates. Test timeout-after-commit by querying the destination before retrying non-idempotent POSTs. Local database rollback can cover one service's writes; it cannot reverse a committed write in another service, which requires idempotency or a compensating/reconciliation flow. The HCM onboarding controller currently performs multiple repository writes without a controller-level transaction, so local all-or-nothing rollback must be enabled in the implementation before that criterion can pass.

## Retry and failure response requirements

Test bounded retry behavior for connectivity failures, HTTP `408`, `429` (honoring `Retry-After`), and selected `5xx` responses. Use environment-configurable exponential backoff with jitter and a maximum attempt count. Verify permanent validation/other `4xx` responses are not retried. Never blindly retry a non-idempotent POST after a timeout; reconcile against the destination or require idempotency first.

For non-2xx responses, malformed responses, connection failures, and exhausted attempts, verify the event is classified and routed to an appropriate stop, retry, or durable dead-letter/manual recovery path. Preserve the event and idempotency keys, execution ID, employee correlation key, endpoint alias, status, attempt history, and sanitized response/error details so operators can reconcile before replay. Redact credentials and unnecessary employee data.

## Alerting requirements

Verify alerts trigger for exhausted retries, permanent failures, authentication/configuration errors, dead-letter growth, and sustained endpoint outages. Alerts should identify environment, process, endpoint alias, severity, time window, failure class, sanitized correlation/execution reference, and runbook/owner. Deduplicate repeated notifications for one incident, use thresholds for transient errors, and confirm recovery/clear behavior. Validate delivery through the environment's approved Boomi monitoring or notification channel; do not include tokens or full employee payloads.

## Proposed trigger event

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

Employee name is not in this event. Either include it in a new approved event contract, or have Boomi query `GET /api/v1/employees/{employeeNumber}` before mapping to ITSM. Keep this choice consistent with how the Boomi trigger is implemented.

## Asset request

```json
{
  "assetId": 1,
  "employeeNumber": "EMP10045",
  "assignedBy": "BOOMI",
  "notes": "HCM onboarding requirement"
}
```

`assetId` must be selected from the real available inventory; the API does not currently choose an asset based on role or equipment policy.

## Status map (confirm enum values before configuration)

HCM onboarding tasks include names such as `BMC IT onboarding request`, `Asset allocation`, `SITA Varsity orientation`, and `Cyber awareness training`; HCM status patch accepts a `TaskStatus` enum. Query task IDs and current statuses, then map each API result to the correct HCM task. Do not assume task IDs or enum spellings.
