package za.co.sita.asset_management.assignment;

import jakarta.validation.constraints.NotBlank;
public record AssignmentRequest(Long assetId, @NotBlank String employeeNumber, String assignedBy, String notes) {}
