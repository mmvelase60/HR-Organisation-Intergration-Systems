package za.co.sita.hcm.employee;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmployeeNumber(String employeeNumber);

    boolean existsByEmployeeNumber(String employeeNumber);

    boolean existsByEmail(String email);

    List<Employee> findByStatusOrderByJoinDateAsc(EmployeeStatus status);
}
