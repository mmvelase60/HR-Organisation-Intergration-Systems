package za.co.sita.hcm.employee;

import jakarta.persistence.*;
import lombok.*;

import java.time.*;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String employeeNumber;
    @Column(nullable = false, length = 80)
    private String firstName;
    @Column(nullable = false, length = 80)
    private String lastName;
    @Column(nullable = false, unique = true, length = 160)
    private String email;
    @Column(length = 30)
    private String phoneNumber;
    @Column(nullable = false, length = 120)
    private String jobTitle;
    @Column(nullable = false, length = 120)
    private String department;
    @Column(length = 30)
    private String employmentType;
    private LocalDate joinDate;
    private LocalDate onboardingDueDate;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EmployeeStatus status;
    @Column(length = 30)
    private String managerEmployeeNumber;
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = OffsetDateTime.now();
        updatedAt = createdAt;
        if (status == null) status = EmployeeStatus.JOINER;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}

