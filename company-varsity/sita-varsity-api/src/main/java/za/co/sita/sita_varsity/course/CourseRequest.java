package za.co.sita.sita_varsity.course;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseRequest(
        @NotBlank @Size(max = 40) String code,
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 80) String category,
        @Size(max = 2000) String description,
        @Min(1) int durationHours,
        @Size(max = 20) String status,
        @NotNull Boolean mandatory) {
}
