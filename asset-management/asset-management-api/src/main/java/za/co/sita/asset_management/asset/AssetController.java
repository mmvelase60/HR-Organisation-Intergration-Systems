package za.co.sita.asset_management.asset;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController @RequestMapping("/api/v1/assets") @RequiredArgsConstructor
public class AssetController {
    private final AssetRepository repo;
    @GetMapping public List<Asset> all(){ return repo.findAll(); }
    @GetMapping("/{id}") public Asset one(@PathVariable Long id){ return repo.findById(id).orElseThrow(); }
    @GetMapping("/status/{status}") public List<Asset> byStatus(@PathVariable AssetStatus status){ return repo.findByStatus(status); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Asset create(@Valid @RequestBody AssetRequest r){
        return repo.save(Asset.builder().assetTag(r.assetTag()).serialNumber(r.serialNumber()).assetType(r.assetType()).make(r.make()).model(r.model()).status(r.status()==null?AssetStatus.AVAILABLE:r.status()).location(r.location()).purchaseDate(r.purchaseDate()).warrantyEndDate(r.warrantyEndDate()).notes(r.notes()).build());
    }
    @PatchMapping("/{id}/status") public Asset status(@PathVariable Long id,@RequestParam AssetStatus status){
        Asset a=one(id);
        if (status == AssetStatus.ASSIGNED || status == AssetStatus.IN_USE || status == AssetStatus.RETURNED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Assignment lifecycle statuses are managed through assignment and return operations");
        if (a.getStatus() == AssetStatus.RETIRED || a.getStatus() == AssetStatus.ASSIGNED || a.getStatus() == AssetStatus.IN_USE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Asset status cannot be changed while retired or assigned");
        a.setStatus(status); return repo.save(a);
    }
}

