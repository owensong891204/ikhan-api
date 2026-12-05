package kr.ikhan.api.fabric;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import kr.ikhan.api.common.NotFoundException;
import kr.ikhan.api.common.PageResponse;
import kr.ikhan.api.common.Site;
import kr.ikhan.api.fabric.FabricDtos.*;
import kr.ikhan.api.inbound.InboundRepository;
import kr.ikhan.api.material.MaterialRepository;
import kr.ikhan.api.media.Media;
import kr.ikhan.api.media.MediaDtos.PublicMedia;
import kr.ikhan.api.media.MediaOwner;
import kr.ikhan.api.media.MediaRepository;
import kr.ikhan.api.common.Locales;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FabricController {
    private final FabricRepository fabrics;
    private final MaterialRepository materials;
    private final InboundRepository inbounds;
    private final MediaRepository media;

    // ---------- 공개 API ----------

    @GetMapping("/v1/fabrics")
    public PageResponse<FabricCard> list(
            @RequestParam(required = false) Site site,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) String color,
            @RequestParam(defaultValue = "ko") String locale,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size) {
        Page<Fabric> result = fabrics.searchPublic(site, blankToNull(material), blankToNull(color),
                PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "id")));
        List<String> keys = result.getContent().stream().map(f -> String.valueOf(f.getId())).toList();
        Map<String, Media> covers = media.findByOwnerTypeAndOwnerKeyInOrderBySortOrderAscIdAsc(MediaOwner.FABRIC, keys)
                .stream().collect(Collectors.toMap(Media::getOwnerKey, Function.identity(), (a, b) -> a));
        return PageResponse.of(result, f -> {
            Media cover = covers.get(String.valueOf(f.getId()));
            return new FabricCard(f.getSku(), f.getMaterial().getCode(),
                    Locales.pick(locale, f.getNameKo(), f.getNameEn()), FabricDtos.splitColors(f.getColors()),
                    f.getGrade().name(), f.getStatus().name(), cover == null ? null : cover.getUrl());
        });
    }

    @GetMapping("/v1/fabrics/{sku}")
    public FabricDetail detail(@PathVariable String sku, @RequestParam(required = false) Site site,
            @RequestParam(defaultValue = "ko") String locale) {
        Fabric f = fabrics.findBySku(sku)
                .filter(x -> x.getStatus() != FabricStatus.HIDDEN)
                .filter(x -> site == null || (site == Site.DOMESTIC ? x.isShowDomestic() : x.isShowExport()))
                .orElseThrow(() -> new NotFoundException("fabric", sku));
        List<PublicMedia> photos = media
                .findByOwnerTypeAndOwnerKeyOrderBySortOrderAscIdAsc(MediaOwner.FABRIC, String.valueOf(f.getId()))
                .stream().map(m -> PublicMedia.of(m, locale)).toList();
        return FabricDetail.of(f, locale, photos);
    }

    // ---------- 관리 API ----------

    @GetMapping("/admin/fabrics")
    public PageResponse<AdminFabric> adminList(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return PageResponse.of(fabrics.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"))),
                AdminFabric::of);
    }

    @GetMapping("/admin/fabrics/{id}")
    public AdminFabric adminGet(@PathVariable Long id) {
        return AdminFabric.of(find(id));
    }

    @PostMapping("/admin/fabrics")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AdminFabric create(@Valid @RequestBody AdminFabric body) {
        Fabric f = new Fabric();
        apply(body, f);
        return AdminFabric.of(fabrics.save(f));
    }

    @PutMapping("/admin/fabrics/{id}")
    @Transactional
    public AdminFabric update(@PathVariable Long id, @Valid @RequestBody AdminFabric body) {
        Fabric f = find(id);
        apply(body, f);
        return AdminFabric.of(f);
    }

    @DeleteMapping("/admin/fabrics/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long id) {
        fabrics.delete(find(id));
    }

    @GetMapping("/admin/fabrics/{id}/lots")
    public List<AdminLot> lots(@PathVariable Long id) {
        return find(id).getLots().stream().map(AdminLot::of).toList();
    }

    @PostMapping("/admin/fabrics/{id}/lots")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AdminLot addLot(@PathVariable Long id, @RequestBody AdminLot body) {
        Fabric f = find(id);
        Lot lot = new Lot();
        lot.setFabric(f);
        applyLot(body, lot);
        f.getLots().add(lot);
        fabrics.flush();
        return AdminLot.of(lot);
    }

    @PutMapping("/admin/fabrics/{id}/lots/{lotId}")
    @Transactional
    public AdminLot updateLot(@PathVariable Long id, @PathVariable Long lotId, @RequestBody AdminLot body) {
        Lot lot = find(id).getLots().stream().filter(l -> l.getId().equals(lotId)).findFirst()
                .orElseThrow(() -> new NotFoundException("lot", lotId));
        applyLot(body, lot);
        return AdminLot.of(lot);
    }

    @DeleteMapping("/admin/fabrics/{id}/lots/{lotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteLot(@PathVariable Long id, @PathVariable Long lotId) {
        find(id).getLots().removeIf(l -> l.getId().equals(lotId));
    }

    private Fabric find(Long id) {
        return fabrics.findById(id).orElseThrow(() -> new NotFoundException("fabric", id));
    }

    private void apply(AdminFabric b, Fabric f) {
        f.setSku(b.sku());
        f.setMaterial(materials.findById(b.materialId())
                .orElseThrow(() -> new NotFoundException("material", b.materialId())));
        f.setNameKo(b.nameKo());
        f.setNameEn(b.nameEn());
        f.setDescriptionKo(b.descriptionKo());
        f.setDescriptionEn(b.descriptionEn());
        f.setComposition(b.composition());
        f.setWidthCm(b.widthCm());
        f.setWeightGsm(b.weightGsm());
        f.setGrade(b.grade() == null ? Grade.B : b.grade());
        f.setDefectNoteKo(b.defectNoteKo());
        f.setDefectNoteEn(b.defectNoteEn());
        f.setColors(b.colors());
        f.setMoq(b.moq());
        f.setPriceNote(b.priceNote());
        f.setStatus(b.status() == null ? FabricStatus.ON_SALE : b.status());
        f.setShowDomestic(b.showDomestic());
        f.setShowExport(b.showExport());
    }

    private void applyLot(AdminLot b, Lot lot) {
        lot.setInbound(b.inboundId() == null ? null
                : inbounds.findById(b.inboundId()).orElseThrow(() -> new NotFoundException("inbound", b.inboundId())));
        lot.setColor(b.color());
        lot.setRollCount(b.rollCount());
        lot.setLengthYd(b.lengthYd());
        lot.setWeightKg(b.weightKg());
        lot.setWarehouseZone(b.warehouseZone());
        lot.setStatus(b.status() == null ? LotStatus.IN_STOCK : b.status());
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
