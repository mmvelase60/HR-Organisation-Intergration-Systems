# Boomi Integration Boundary

## Ownership
- HCM: employee and employment lifecycle
- SITA Varsity: course catalogue, enrolments, progress, completion/certificates
- Boomi: routing, transformation, orchestration, API/event integration, monitoring

## Future events
`COURSE_ASSIGNED`, `COURSE_STARTED`, `COURSE_COMPLETED`, `CERTIFICATE_ISSUED`

## Onboarding flow
1. HCM creates employee.
2. HCM onboarding contains Varsity tasks.
3. Boomi receives onboarding requirement.
4. Boomi creates Varsity enrolments using employeeNumber.
5. Varsity tracks training.
6. Completion becomes an event/API response.
7. Boomi sends completion state to HCM Employee 360.
