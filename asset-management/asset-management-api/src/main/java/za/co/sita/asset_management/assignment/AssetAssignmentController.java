package za.co.sita.asset_management.assignment;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import za.co.sita.asset_management.asset.Asset;
import za.co.sita.asset_management.asset.AssetRepository;
import za.co.sita.asset_management.asset.AssetStatus;

import java.time.LocalDateTime;
import java.util.List;

@RestController @RequestMapping("/api/v1/assignments") @RequiredArgsConstructor
public class AssetAssignmentController {
    private final AssetAssignmentRepository assignments; private final AssetRepository assets;
    @GetMapping public List<AssetAssignment> all(){ return assignments.findAll(); }
    @GetMapping("/employee/{employeeNumber}") public List<AssetAssignment> employee(@PathVariable String employeeNumber){ return assignments.findByEmployeeNumberOrderByAssignedAtDesc(employeeNumber); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public AssetAssignment assign(@Valid @RequestBody AssignmentRequest r){
        Asset asset=assets.findById(r.assetId()).orElseThrow();
        if(asset.getStatus()!= AssetStatus.AVAILABLE && asset.getStatus()!=AssetStatus.RETURNED) throw new IllegalStateException("Asset is not available for assignment");
        asset.setStatus(AssetStatus.ASSIGNED); assets.save(asset);
        return assignments.save(AssetAssignment.builder().asset(asset).employeeNumber(r.employeeNumber()).assignedAt(LocalDateTime.now()).status(AssignmentStatus.ACTIVE).assignedBy(r.assignedBy()).notes(r.notes()).build());
    }
    @PostMapping("/{id}/return") public AssetAssignment returnAsset(@PathVariable Long id){
        AssetAssignment a=assignments.findById(id).orElseThrow(); if(a.getStatus()==AssignmentStatus.RETURNED) return a;
        a.setStatus(AssignmentStatus.RETURNED); a.setReturnedAt(LocalDateTime.now()); a.getAsset().setStatus(AssetStatus.RETURNED); assets.save(a.getAsset()); return assignments.save(a);
    }
}
