package za.co.sita.asset_management.asset;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByStatus(AssetStatus status);
    List<Asset> findByAssetTypeIgnoreCase(String assetType);
}
