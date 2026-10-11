package za.co.sita.asset_management.asset;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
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
    @PatchMapping("/{id}/status") public Asset status(@PathVariable Long id,@RequestParam AssetStatus status){ Asset a=one(id); a.setStatus(status); return repo.save(a); }
}

