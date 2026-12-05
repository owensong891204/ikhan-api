package kr.ikhan.api.material;

import jakarta.validation.constraints.NotBlank;
import kr.ikhan.api.common.Locales;

public final class MaterialDtos {
    private MaterialDtos() {}

    /** 공개 API 응답: 요청 언어로 해석된 값. */
    public record PublicMaterial(String code, String name, String description, String coverImageUrl) {
        public static PublicMaterial of(Material m, String locale) {
            return new PublicMaterial(
                    m.getCode(),
                    Locales.pick(locale, m.getNameKo(), m.getNameEn()),
                    Locales.pick(locale, m.getDescriptionKo(), m.getDescriptionEn()),
                    m.getCoverImageUrl());
        }
    }

    /** 관리 API 응답/요청: ko, en 두 칸 모두. */
    public record AdminMaterial(
            Long id,
            @NotBlank String code,
            @NotBlank String nameKo,
            String nameEn,
            String descriptionKo,
            String descriptionEn,
            String coverImageUrl,
            int sortOrder) {
        public static AdminMaterial of(Material m) {
            return new AdminMaterial(m.getId(), m.getCode(), m.getNameKo(), m.getNameEn(), m.getDescriptionKo(),
                    m.getDescriptionEn(), m.getCoverImageUrl(), m.getSortOrder());
        }

        public void applyTo(Material m) {
            m.setCode(code);
            m.setNameKo(nameKo);
            m.setNameEn(nameEn);
            m.setDescriptionKo(descriptionKo);
            m.setDescriptionEn(descriptionEn);
            m.setCoverImageUrl(coverImageUrl);
            m.setSortOrder(sortOrder);
        }
    }
}
