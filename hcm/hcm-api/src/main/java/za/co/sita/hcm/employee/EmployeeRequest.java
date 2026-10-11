package za.co.sita.hcm.employee;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EmployeeRequest(@NotBlank String employeeNumber, @NotBlank String firstName, @NotBlank String lastName,
                              @Email @NotBlank String email, String phoneNumber, @NotBlank String jobTitle,
                              @NotBlank String department, String employmentType, @NotNull LocalDate joinDate,
                              LocalDate onboardingDueDate, String managerEmployeeNumber) {
}