package za.co.sita.sita_varsity.enrollment;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.util.StringUtils;
import za.co.sita.sita_varsity.course.Course;
import za.co.sita.sita_varsity.course.CourseRepository;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentRepository enrollments;
    private final CourseRepository courses;

    @GetMapping
    public List<Enrollment> all() {
        return enrollments.findAllByOrderByAssignedAtDesc();
    }

    @GetMapping("/{id}")
    public Enrollment one(@PathVariable Long id) {
        return enrollments.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));
    }

    @GetMapping("/employee/{employeeNumber}")
    public List<Enrollment> byEmployee(@PathVariable String employeeNumber) {
        return enrollments.findByEmployeeNumberIgnoreCaseOrderByAssignedAtDesc(employeeNumber.trim());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Enrollment assign(@Valid @RequestBody EnrollmentRequest request,
                             @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        String employeeNumber = request.employeeNumber().trim();
        String normalizedKey = StringUtils.hasText(idempotencyKey) ? idempotencyKey.trim() : null;
        if (normalizedKey != null) {
            if (normalizedKey.length() > 100)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Idempotency-Key must be at most 100 characters");
            var previous = enrollments.findByIdempotencyKey(normalizedKey);
            if (previous.isPresent()) {
                Enrollment existing = previous.get();
                if (!existing.getEmployeeNumber().equalsIgnoreCase(employeeNumber)
                        || !existing.getCourse().getId().equals(request.courseId()))
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Idempotency-Key was already used for a different enrollment");
                return existing;
            }
        }
        Course course = courses.findById(request.courseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        if (!"ACTIVE".equalsIgnoreCase(course.getStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inactive courses cannot be assigned");
        var priorEnrollment = enrollments.findByEmployeeNumberIgnoreCaseAndCourseId(employeeNumber, course.getId());
        if (priorEnrollment.isPresent()) {
            Enrollment existing = priorEnrollment.get();
            if (existing.getStatus() != EnrollmentStatus.CANCELLED)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee is already enrolled in this course");
            if (normalizedKey != null) existing.setIdempotencyKey(normalizedKey);
            existing.setStatus(EnrollmentStatus.ASSIGNED);
            existing.setProgressPercent(0);
            existing.setDueAt(request.dueAt());
            existing.setStartedAt(null);
            existing.setCompletedAt(null);
            existing.setCertificateReference(null);
            existing.setAssignedAt(OffsetDateTime.now());
            return enrollments.save(existing);
        }
        return enrollments.save(Enrollment.builder().employeeNumber(employeeNumber).idempotencyKey(normalizedKey).course(course)
                .status(EnrollmentStatus.ASSIGNED).progressPercent(0).dueAt(request.dueAt())
                .assignedAt(OffsetDateTime.now()).build());
    }

    @PatchMapping("/{id}/progress")
    @Transactional
    public Enrollment progress(@PathVariable Long id, @RequestParam int percent) {
        if (percent < 0 || percent > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Progress percent must be between 0 and 100");
        Enrollment enrollment = one(id);
        if (enrollment.getStatus() == EnrollmentStatus.CANCELLED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cancelled enrollment cannot be updated");
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED && percent < 100)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Completed enrollment cannot be moved backwards");

        enrollment.setProgressPercent(percent);
        if (percent == 100) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(enrollment.getCompletedAt() == null ? OffsetDateTime.now() : enrollment.getCompletedAt());
            if (enrollment.getCertificateReference() == null || enrollment.getCertificateReference().isBlank())
                enrollment.setCertificateReference("SITAV-" + enrollment.getId());
        } else if (percent > 0) {
            enrollment.setStatus(EnrollmentStatus.IN_PROGRESS);
            if (enrollment.getStartedAt() == null) enrollment.setStartedAt(OffsetDateTime.now());
        } else {
            enrollment.setStatus(EnrollmentStatus.ASSIGNED);
            enrollment.setStartedAt(null);
        }
        return enrollments.save(enrollment);
    }

    @PostMapping("/{id}/cancel")
    @Transactional
    public Enrollment cancel(@PathVariable Long id) {
        Enrollment enrollment = one(id);
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Completed enrollment cannot be cancelled");
        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        return enrollments.save(enrollment);
    }
}
