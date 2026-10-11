# HCM V1 Domain Model

## Employee
System of record for the employee identity and employment profile used by HCM.

Key fields: employeeNumber, name, email, phone, jobTitle, department, employmentType, joinDate, managerEmployeeNumber, status.

## Onboarding
One onboarding journey per employee. Tracks overall status, target completion date and percentage.

## OnboardingTask
Tasks owned by HCM or an external system. `ownerSystem` is deliberately included so Boomi can correlate cross-system progress.

Examples:
- HCM employee record verification
- BMC IT onboarding request
- Asset allocation
- SITA Varsity orientation
- Cyber awareness training
- Final HCM onboarding verification

## Employee status
JOINER -> ONBOARDING -> ACTIVE

ON_HOLD can pause a journey. EXITED is reserved for the future employee-exit module.
