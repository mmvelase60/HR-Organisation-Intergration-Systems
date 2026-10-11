package za.co.sita.itsm.request;

import jakarta.validation.constraints.*;

public record ServiceRequestRequest(@NotBlank String employeeNumber, @NotBlank String employeeName,
                                    @NotBlank String serviceType, @NotBlank String summary,
                                    @NotNull ServiceRequestPriority priority, @NotBlank String assignedGroup,
                                    String sourceSystem) {
}

