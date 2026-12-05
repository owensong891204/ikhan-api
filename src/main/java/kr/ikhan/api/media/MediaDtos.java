package kr.ikhan.api.media;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.ikhan.api.common.Locales;

public final class MediaDtos {
    private MediaDtos() {}

    public record PublicMedia(String url, String kind, String alt) {
        public static PublicMedia of(Media m, String locale) {
            return new PublicMedia(m.getUrl(), m.getKind().name(), Locales.pick(locale, m.getAltKo(), m.getAltEn()));
        }
    }

    public record AdminMedia(Long id, @NotBlank String url, MediaKind kind, String altKo, String altEn,
            @NotNull MediaOwner ownerType, @NotBlank String ownerKey, int sortOrder) {
        public static AdminMedia of(Media m) {
            return new AdminMedia(m.getId(), m.getUrl(), m.getKind(), m.getAltKo(), m.getAltEn(), m.getOwnerType(),
                    m.getOwnerKey(), m.getSortOrder());
        }

        public void applyTo(Media m) {
            m.setUrl(url);
            m.setKind(kind == null ? MediaKind.IMAGE : kind);
            m.setAltKo(altKo);
            m.setAltEn(altEn);
            m.setOwnerType(ownerType);
            m.setOwnerKey(ownerKey);
            m.setSortOrder(sortOrder);
        }
    }

    public record UploadUrlRequest(@NotBlank String fileName, @NotBlank String contentType) {}

    public record UploadUrlResponse(String uploadUrl, String publicUrl) {}
}
