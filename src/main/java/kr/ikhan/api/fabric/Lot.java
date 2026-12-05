package kr.ikhan.api.fabric;

import jakarta.persistence.*;
import java.math.BigDecimal;
import kr.ikhan.api.common.BaseEntity;
import kr.ikhan.api.inbound.Inbound;
import lombok.Getter;
import lombok.Setter;

/** 입고 단위 재고 로트: 색상별 롤 수와 수량. */
@Getter
@Setter
@Entity
@Table(name = "lots")
public class Lot extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fabric_id")
    private Fabric fabric;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inbound_id")
    private Inbound inbound;

    private String color;

    @Column(nullable = false)
    private int rollCount;

    private BigDecimal lengthYd;

    private BigDecimal weightKg;

    /** 창고 구역 */
    private String warehouseZone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LotStatus status = LotStatus.IN_STOCK;
}
