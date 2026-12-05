package kr.ikhan.api.media;

import jakarta.persistence.*;
import kr.ikhan.api.common.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "media", indexes = @Index(name = "idx_media_owner", columnList = "ownerType, ownerKey"))
public class Media extends BaseEntity {
    @Column(nullable = false, length = 1000)
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MediaKind kind = MediaKind.IMAGE;

    private String altKo;

    private String altEn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MediaOwner ownerType;

    /** 대상 식별자: FABRIC/INBOUND 는 id, PAGE 는 페이지 키 (예: "warehouse") */
    @Column(nullable = false, length = 100)
    private String ownerKey;

    @Column(nullable = false)
    private int sortOrder;
}
