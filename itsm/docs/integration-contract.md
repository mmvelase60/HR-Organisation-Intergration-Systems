# BMC ITSM Integration Contract

## Events
- `IT_REQUEST_CREATED`
- `IT_REQUEST_APPROVED`
- `IT_REQUEST_IN_PROGRESS`
- `IT_REQUEST_COMPLETED`
- `IT_REQUEST_CANCELLED`

## Key fields
`requestNumber`, `employeeNumber`, `serviceType`, `summary`, `priority`, `status`, `assignedGroup`, `assignedTo`, `sourceSystem`, `createdAt`, `updatedAt`.

## Ownership
BMC ITSM owns service-request workflow and fulfillment status. HCM owns employee and onboarding records. Boomi transforms, routes, orchestrates and monitors the exchange.
