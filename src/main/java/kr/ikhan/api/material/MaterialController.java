package kr.ikhan.api.material;

import jakarta.validation.Valid;
import java.util.List;
import kr.ikhan.api.common.NotFoundException;
import kr.ikhan.api.material.MaterialDtos.AdminMaterial;
import kr.ikhan.api.material.MaterialDtos.PublicMaterial;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class MaterialController {
    private final MaterialRepository materials;

    @GetMapping("/v1/materials")
    public List<PublicMaterial> list(@RequestParam(defaultValue = "ko") String locale) {
        return materials.findAllByOrderBySortOrderAscIdAsc().stream().map(m -> PublicMaterial.of(m, locale)).toList();
    }

    @GetMapping("/admin/materials")
    public List<AdminMaterial> adminList() {
        return materials.findAllByOrderBySortOrderAscIdAsc().stream().map(AdminMaterial::of).toList();
    }

    @PostMapping("/admin/materials")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AdminMaterial create(@Valid @RequestBody AdminMaterial body) {
        Material m = new Material();
        body.applyTo(m);
        return AdminMaterial.of(materials.save(m));
    }

    @PutMapping("/admin/materials/{id}")
    @Transactional
    public AdminMaterial update(@PathVariable Long id, @Valid @RequestBody AdminMaterial body) {
        Material m = materials.findById(id).orElseThrow(() -> new NotFoundException("material", id));
        body.applyTo(m);
        return AdminMaterial.of(m);
    }

    @DeleteMapping("/admin/materials/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        materials.deleteById(id);
    }
}
