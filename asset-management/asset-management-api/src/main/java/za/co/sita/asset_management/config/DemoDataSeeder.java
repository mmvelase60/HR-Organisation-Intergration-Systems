package za.co.sita.asset_management.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import za.co.sita.asset_management.asset.Asset;
import za.co.sita.asset_management.asset.AssetRepository;
import za.co.sita.asset_management.asset.AssetStatus;
import za.co.sita.asset_management.assignment.AssetAssignment;
import za.co.sita.asset_management.assignment.AssetAssignmentRepository;
import za.co.sita.asset_management.assignment.AssignmentStatus;

import java.time.LocalDate;
@Configuration @RequiredArgsConstructor public class DemoDataSeeder {
    @Bean CommandLineRunner seed(AssetRepository assets, AssetAssignmentRepository assignments){ return args->{
        if(assets.count()>0)return;
        Asset laptop=assets.save(Asset.builder().assetTag("LAP-000184").serialNumber("DL184-9K2X").assetType("Laptop").make("Dell").model("Latitude 5450").status(AssetStatus.ASSIGNED).location("Pretoria IT Store").purchaseDate(LocalDate.of(2026,2,10)).warrantyEndDate(LocalDate.of(2029,2,10)).notes("Standard developer laptop").build());
        Asset monitor=assets.save(Asset.builder().assetTag("MON-000332").serialNumber("MON332-4A8P").assetType("Monitor").make("Dell").model("P2425H").status(AssetStatus.AVAILABLE).location("Pretoria IT Store").purchaseDate(LocalDate.of(2026,3,3)).build());
        Asset headset=assets.save(Asset.builder().assetTag("HST-000091").serialNumber("HST091-7Q1M").assetType("Headset").make("Jabra").model("Evolve2 40").status(AssetStatus.AVAILABLE).location("Pretoria IT Store").build());
        assignments.save(AssetAssignment.builder().asset(laptop).employeeNumber("EMP10045").assignedAt(java.time.LocalDateTime.now().minusDays(1)).status(AssignmentStatus.ACTIVE).assignedBy("IT-STORE").notes("New joiner allocation").build());
        assets.save(Asset.builder().assetTag("ACC-000455").serialNumber("ACC455-3D8R").assetType("Access Card").make("SITA").model("Staff Access Card").status(AssetStatus.RESERVED).location("Pretoria Security").build());
    }; }
}

