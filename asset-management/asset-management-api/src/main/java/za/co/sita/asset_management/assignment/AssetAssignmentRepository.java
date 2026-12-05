package za.co.sita.asset_management.assignment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AssetAssignmentRepository extends JpaRepository<AssetAssignment, Long> {
    List<AssetAssignment> findByEmployeeNumberOrderByAssignedAtDesc(String employeeNumber);
    List<AssetAssignment> findByStatus(AssignmentStatus status);
    boolean existsByAssetIdAndStatus(Long assetId, AssignmentStatus status);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select a from AssetAssignment a where a.id = :id")
    java.util.Optional<AssetAssignment> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
