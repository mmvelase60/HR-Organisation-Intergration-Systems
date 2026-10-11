# Boomi Integration Boundary

## Future inbound API
`POST /api/v1/assignments`

Payload concept:
```json
{
  "assetId": 1,
  "employeeNumber": "EMP10045",
  "assignedBy": "BOOMI",
  "notes": "HCM onboarding requirement"
}
```

## Future events
- ASSET_REQUESTED
- ASSET_RESERVED
- ASSET_ASSIGNED
- ASSET_RETURNED
- ASSET_MAINTENANCE_STARTED
- ASSET_RETIRED

## Ownership
HCM owns employee identity and onboarding state. Asset Management owns asset state and allocation history. Boomi owns orchestration, transformation, routing, retries, monitoring and cross-system integration.
