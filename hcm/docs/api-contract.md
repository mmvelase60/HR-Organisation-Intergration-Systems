# Boomi-facing API Contract V1

Base URL: `/api/v1`

## Employees
GET `/employees`
GET `/employees/{employeeNumber}`
GET `/employees/status/{status}`
POST `/employees`
PATCH `/employees/{employeeNumber}/status?status=ONBOARDING`

## Onboarding
POST `/onboarding`
GET `/onboarding/{employeeNumber}`
GET `/onboarding/{employeeNumber}/tasks`
PATCH `/onboarding/{employeeNumber}/tasks/{taskId}?status=COMPLETED`

## Dashboard
GET `/dashboard`

The API intentionally uses `employeeNumber` as the cross-system business key. This becomes the correlation identifier for Boomi integrations with Asset Management, Varsity and BMC ITSM.
