# Boomi Integration Boundary

## Ownership
- HCM: employee and employment lifecycle
- SITA Varsity: course catalogue, enrolments, progress, completion/certificates
- Boomi: routing, transformation, orchestration, API/event integration, monitoring

## Future events
`COURSE_ASSIGNED`, `COURSE_STARTED`, `COURSE_COMPLETED`, `CERTIFICATE_ISSUED`

## Implemented enrollment contract
- Create an enrollment with `POST /api/v1/enrollments` and `{ "employeeNumber": "EMP10045", "courseId": 1, "dueAt": "2026-11-30" }`.
- Send a stable `Idempotency-Key` per employee/course assignment (for example, `eventId-courseId`); one onboarding event can create several course enrollments, each with its own key. Repeating the same key and payload returns the recorded enrollment.
- Use `GET /api/v1/enrollments/employee/{employeeNumber}` for reconciliation.
- Update progress with `PATCH /api/v1/enrollments/{id}/progress?percent=75`. `100` completes the enrollment and assigns a certificate reference; values outside `0..100` are rejected.
- Cancel an incomplete enrollment with `POST /api/v1/enrollments/{id}/cancel`.
- A cancelled course assignment can be reopened for the same employee and course; the same enrollment ID is reused and progress is reset.
- All endpoints require HTTP Basic credentials configured on the service. Store them in the Boomi environment connection/secret store, never in a process payload or logs.

The enrollment response contains `id`, `employeeNumber`, nested `course`, `status`, `progressPercent`, optional `dueAt`, optional `certificateReference`, and timestamps. Status values are `ASSIGNED`, `IN_PROGRESS`, `COMPLETED`, and `CANCELLED`.

## Onboarding flow
1. HCM creates employee.
2. HCM onboarding contains Varsity tasks.
3. Boomi receives onboarding requirement.
4. Boomi creates Varsity enrolments using employeeNumber.
5. Varsity tracks training.
6. Completion becomes an event/API response.
7. Boomi sends completion state to HCM Employee 360.
