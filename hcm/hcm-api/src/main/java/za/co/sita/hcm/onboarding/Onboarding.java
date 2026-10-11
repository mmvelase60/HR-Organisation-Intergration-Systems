package za.co.sita.hcm.onboarding;

import jakarta.persistence.*;
import lombok.*;
import za.co.sita.hcm.employee.Employee;

import java.time.*;

@Entity
@Table(name = "onboardings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Onboarding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Employee employee;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OnboardingStatus status;
    private LocalDate startDate;
    private LocalDate targetCompletionDate;
    private Integer completionPercentage;
    private OffsetDateTime completedAt;
    @Column(length = 1000)
    private String notes;
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = OffsetDateTime.now();
        updatedAt = createdAt;
        if (status == null) status = OnboardingStatus.NOT_STARTED;
        if (completionPercentage == null) completionPercentage = 0;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}

