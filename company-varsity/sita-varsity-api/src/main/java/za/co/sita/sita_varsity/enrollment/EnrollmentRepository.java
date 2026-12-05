package za.co.sita.sita_varsity.enrollment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findAllByOrderByAssignedAtDesc();
    List<Enrollment> findByEmployeeNumberIgnoreCaseOrderByAssignedAtDesc(String employeeNumber);
    boolean existsByEmployeeNumberIgnoreCaseAndCourseId(String employeeNumber, Long courseId);
    Optional<Enrollment> findByEmployeeNumberIgnoreCaseAndCourseId(String employeeNumber, Long courseId);
    Optional<Enrollment> findByIdempotencyKey(String idempotencyKey);
}
