package za.co.sita.asset_management.asset;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
public record AssetRequest(@NotBlank String assetTag, String serialNumber, @NotBlank String assetType, String make, String model, AssetStatus status, String location, LocalDate purchaseDate, LocalDate warrantyEndDate, String notes) {}
