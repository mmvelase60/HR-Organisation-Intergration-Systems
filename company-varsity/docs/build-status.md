# Build Status — V1

Implemented:
- Persistent course catalogue with create and activate/deactivate operations
- Employee enrollments with duplicate prevention, optional due dates, and idempotency-key support
- Progress lifecycle, completion timestamps, and generated certificate references
- Enrollment cancellation for incomplete courses
- Non-production seed courses and authenticated API routes
- Varsity frontend sign-in, course assignment, employee training lookup, progress updates, and visible request errors
- API and Boomi contract documentation

Validation: backend `mvn test` passed (1 test, 0 failures) using the isolated H2 test database. Frontend `npm run build` passed. `npm install` generated `package-lock.json`; local dependencies and Angular caches are excluded by the frontend `.gitignore`.
