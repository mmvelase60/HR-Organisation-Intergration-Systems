package za.co.sita.hcm.onboarding;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record OnboardingRequest(@NotBlank String employeeNumber, @NotNull LocalDate targetCompletionDate) {
}

