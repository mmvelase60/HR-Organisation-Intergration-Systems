package za.co.sita.hcm.onboarding;

import jakarta.persistence.*;
import lombok.*;

import java.time.*;

@Entity
@Table(name = "onboarding_tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "onboarding_id", nullable = false)
    private Onboarding onboarding;
    @Column(nullable = false, length = 120)
    private String taskName;
    @Column(nullable = false, length = 40)
    private String ownerSystem;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskStatus status;
    @Column(length = 500)
    private String externalReference;
    @Column(length = 1000)
    private String notes;
    private OffsetDateTime completedAt;
}

