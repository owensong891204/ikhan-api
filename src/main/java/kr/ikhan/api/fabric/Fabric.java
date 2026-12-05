package kr.ikhan.api.fabric;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import kr.ikhan.api.common.BaseEntity;
import kr.ikhan.api.material.Material;
import lombok.Getter;
import lombok.Setter;

/** 갤러리·상세에 보이는 원단 품목. 수량은 Lot 에 둔다. */
@Getter
@Setter
@Entity
@Table(name = "fabrics")
public class Fabric extends BaseEntity {
    @Column(nullable = false, unique = true, length = 60)
    private String sku;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id")
    private Material material;

    @Column(nullable = false)
    private String nameKo;

    private String nameEn;

    @Column(columnDefinition = "text")
    private String descriptionKo;

    @Column(columnDefinition = "text")
    private String descriptionEn;

    /** 혼용률, 예: "Poly 95% / Span 5%" */
    private String composition;

    private Integer widthCm;

    private Integer weightGsm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Grade grade = Grade.B;

    /** B급 사유 (이염, 미세 얼룩 등) */
    @Column(columnDefinition = "text")
    private String defectNoteKo;

    @Column(columnDefinition = "text")
    private String defectNoteEn;

    /** 쉼표로 구분한 색상 목록 */
    private String colors;

    /** 최소 주문 수량 설명, 예: "1롤", "500 yd" */
    private String moq;

    /** 가격 안내 문구 (기본은 "문의") */
    private String priceNote;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FabricStatus status = FabricStatus.ON_SALE;

    @Column(nullable = false)
    private boolean showDomestic = true;

    @Column(nullable = false)
    private boolean showExport = true;

    @OneToMany(mappedBy = "fabric", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Lot> lots = new ArrayList<>();
}
