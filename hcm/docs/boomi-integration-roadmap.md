# Boomi Integration Roadmap

## V1 integration boundaries

HCM is the employee/onboarding source for the showcase. Boomi consumes HCM employee/onboarding APIs and coordinates downstream systems.

### HCM -> Boomi
- Employee created
- Onboarding started
- Employee record updated

### Boomi -> BMC ITSM
- Create/retrieve employee onboarding service request
- Retrieve request status/reference

### Boomi -> Asset Management
- Create asset requirement
- Retrieve assignment status
- Retrieve assigned asset details

### Boomi -> Varsity
- Create learner profile
- Assign onboarding learning path
- Retrieve course completion status

### Boomi -> HCM
- Synchronise external references and statuses
- Update onboarding task state
- Calculate/display overall onboarding progress

The HCM portal should never need to know the internal API/data model of Asset, Varsity or BMC. Boomi owns those transformations and orchestration flows.
