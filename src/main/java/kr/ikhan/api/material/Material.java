package kr.ikhan.api.material;

import jakarta.persistence.*;
import kr.ikhan.api.common.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/** 소재 분류 (ITY, 실크, 면 ...). */
@Getter
@Setter
@Entity
@Table(name = "materials")
public class Material extends BaseEntity {
    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false)
    private String nameKo;

    private String nameEn;

    @Column(columnDefinition = "text")
    private String descriptionKo;

    @Column(columnDefinition = "text")
    private String descriptionEn;

    private String coverImageUrl;

    @Column(nullable = false)
    private int sortOrder;
}
