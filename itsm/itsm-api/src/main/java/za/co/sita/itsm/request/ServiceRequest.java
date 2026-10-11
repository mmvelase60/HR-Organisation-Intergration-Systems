package za.co.sita.itsm.request;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ServiceRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String requestNumber;
    private String employeeNumber;
    private String employeeName;
    private String serviceType;
    private String summary;
    @Enumerated(EnumType.STRING)
    private ServiceRequestStatus status;
    @Enumerated(EnumType.STRING)
    private ServiceRequestPriority priority;
    private String assignedGroup;
    private String assignedTo;
    private String sourceSystem;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String resolutionNotes;
}
