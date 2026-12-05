package kr.ikhan.api.content;

import jakarta.persistence.*;
import kr.ikhan.api.common.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/** 사이트 문구·규모 수치 (예: hero.title, stats.warehouse_m2, stats.containers_per_week). */
@Getter
@Setter
@Entity
@Table(name = "site_contents", uniqueConstraints = @UniqueConstraint(columnNames = {"contentKey", "locale"}))
public class SiteContent extends BaseEntity {
    @Column(nullable = false, length = 100)
    private String contentKey;

    @Column(nullable = false, length = 10)
    private String locale;

    @Column(name = "content_value", columnDefinition = "text", nullable = false)
    private String value;
}
