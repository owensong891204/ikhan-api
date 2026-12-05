package kr.ikhan.api.fabric;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import kr.ikhan.api.common.Locales;
import kr.ikhan.api.media.MediaDtos.PublicMedia;

public final class FabricDtos {
    private FabricDtos() {}

    static List<String> splitColors(String colors) {
        if (colors == null || colors.isBlank()) {
            return List.of();
        }
        return Arrays.stream(colors.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    static int rollsInStock(Fabric f) {
        return f.getLots().stream().filter(l -> l.getStatus() == LotStatus.IN_STOCK).mapToInt(Lot::getRollCount).sum();
    }

    public record FabricCard(String sku, String materialCode, String name, List<String> colors, String grade,
            String status, String coverImageUrl) {}

    public record FabricDetail(String sku, String materialCode, String name, String description, String composition,
            Integer widthCm, Integer weightGsm, String grade, String defectNote, List<String> colors, String moq,
            String priceNote, String status, int rollsInStock, List<PublicMedia> media) {
        public static FabricDetail of(Fabric f, String locale, List<PublicMedia> media) {
            return new FabricDetail(f.getSku(), f.getMaterial().getCode(),
                    Locales.pick(locale, f.getNameKo(), f.getNameEn()),
                    Locales.pick(locale, f.getDescriptionKo(), f.getDescriptionEn()), f.getComposition(),
                    f.getWidthCm(), f.getWeightGsm(), f.getGrade().name(),
                    Locales.pick(locale, f.getDefectNoteKo(), f.getDefectNoteEn()), splitColors(f.getColors()),
                    f.getMoq(), f.getPriceNote(), f.getStatus().name(), FabricDtos.rollsInStock(f), media);
        }
    }

    public record AdminFabric(
            Long id,
            @NotBlank String sku,
            @NotNull Long materialId,
            @NotBlank String nameKo,
            String nameEn,
            String descriptionKo,
            String descriptionEn,
            String composition,
            Integer widthCm,
            Integer weightGsm,
            Grade grade,
            String defectNoteKo,
            String defectNoteEn,
            String colors,
            String moq,
            String priceNote,
            FabricStatus status,
            boolean showDomestic,
            boolean showExport,
            int rollsInStock) {
        public static AdminFabric of(Fabric f) {
            return new AdminFabric(f.getId(), f.getSku(), f.getMaterial().getId(), f.getNameKo(), f.getNameEn(),
                    f.getDescriptionKo(), f.getDescriptionEn(), f.getComposition(), f.getWidthCm(),
                    f.getWeightGsm(), f.getGrade(), f.getDefectNoteKo(), f.getDefectNoteEn(), f.getColors(),
                    f.getMoq(), f.getPriceNote(), f.getStatus(), f.isShowDomestic(), f.isShowExport(),
                    FabricDtos.rollsInStock(f));
        }
    }

    public record AdminLot(Long id, Long inboundId, String color, int rollCount, BigDecimal lengthYd,
            BigDecimal weightKg, String warehouseZone, LotStatus status) {
        public static AdminLot of(Lot l) {
            return new AdminLot(l.getId(), l.getInbound() == null ? null : l.getInbound().getId(), l.getColor(),
                    l.getRollCount(), l.getLengthYd(), l.getWeightKg(), l.getWarehouseZone(), l.getStatus());
        }
    }
}
