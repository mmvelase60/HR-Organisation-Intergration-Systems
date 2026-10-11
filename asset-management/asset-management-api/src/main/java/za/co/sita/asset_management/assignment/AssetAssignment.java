package za.co.sita.asset_management.assignment;

import jakarta.persistence.*;
import lombok.*;
import za.co.sita.asset_management.asset.Asset;

import java.time.LocalDateTime;

@Entity @Table(name="asset_assignments") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AssetAssignment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false, fetch=FetchType.EAGER) private Asset asset;
    @Column(nullable=false) private String employeeNumber;
    @Column(nullable=false) private LocalDateTime assignedAt;
    private LocalDateTime returnedAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private AssignmentStatus status;
    private String assignedBy;
    @Column(length=1000) private String notes;
}

