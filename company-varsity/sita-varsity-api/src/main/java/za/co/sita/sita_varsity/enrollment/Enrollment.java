package za.co.sita.sita_varsity.enrollment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Index;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import za.co.sita.sita_varsity.course.Course;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "enrollments",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_enrollment_employee_course", columnNames = {"employee_number", "course_id"}),
                @UniqueConstraint(name = "uk_enrollment_idempotency_key", columnNames = "idempotency_key")
        },
        indexes = @Index(name = "idx_enrollment_employee", columnList = "employee_number"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_number", nullable = false, length = 40)
    private String employeeNumber;

    @Column(name = "idempotency_key", length = 100)
    private String idempotencyKey;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EnrollmentStatus status;

    @Column(nullable = false)
    private int progressPercent;

    private LocalDate dueAt;

    @Column(length = 160)
    private String certificateReference;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime assignedAt;

    private OffsetDateTime startedAt;
    private OffsetDateTime completedAt;
}
