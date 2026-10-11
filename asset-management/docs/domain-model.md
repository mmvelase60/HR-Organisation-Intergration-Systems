# Asset Management Domain Model

## Asset
The system of record for an asset: asset tag, serial number, type, make/model, status, location, purchase/warranty information.

## AssetAssignment
Historical relationship between an asset and an HCM employee number. The employee record itself remains owned by HCM.

## Lifecycle
AVAILABLE → RESERVED → ASSIGNED → IN_USE → RETURNED → MAINTENANCE → AVAILABLE

RETired is terminal for normal operations.

## Integration boundary
Employee identity is represented by `employeeNumber`, not a foreign key to HCM. This keeps the services independently deployable and lets Boomi perform API/event orchestration.
