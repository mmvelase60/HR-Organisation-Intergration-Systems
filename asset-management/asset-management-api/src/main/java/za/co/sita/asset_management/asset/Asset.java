package za.co.sita.asset_management.asset;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity @Table(name="assets") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Asset {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true) private String assetTag;
    @Column(unique=true) private String serialNumber;
    @Column(nullable=false) private String assetType;
    private String make;
    private String model;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private AssetStatus status;
    private String location;
    private LocalDate purchaseDate;
    private LocalDate warrantyEndDate;
    @Column(length=1000) private String notes;
}
