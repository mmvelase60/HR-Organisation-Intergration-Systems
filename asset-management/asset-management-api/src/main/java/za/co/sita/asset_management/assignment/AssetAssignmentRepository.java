package za.co.sita.asset_management.assignment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AssetAssignmentRepository extends JpaRepository<AssetAssignment, Long> {
    List<AssetAssignment> findByEmployeeNumberOrderByAssignedAtDesc(String employeeNumber);
    List<AssetAssignment> findByStatus(AssignmentStatus status);
}
