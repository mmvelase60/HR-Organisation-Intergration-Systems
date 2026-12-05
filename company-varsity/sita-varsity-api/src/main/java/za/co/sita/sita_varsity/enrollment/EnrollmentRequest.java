package za.co.sita.sita_varsity.enrollment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.FutureOrPresent;

import java.time.LocalDate;

public record EnrollmentRequest(
        @NotBlank @Size(max = 40) String employeeNumber,
        @NotNull Long courseId,
        @FutureOrPresent LocalDate dueAt) {
}
