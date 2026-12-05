package kr.ikhan.api.inbound;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import kr.ikhan.api.common.BaseEntity;
import kr.ikhan.api.fabric.Lot;
import lombok.Getter;
import lombok.Setter;

/** "이번 주 입고" 피드 항목. */
@Getter
@Setter
@Entity
@Table(name = "inbounds")
public class Inbound extends BaseEntity {
    @Column(nullable = false)
    private LocalDate arrivedOn;

    @Column(nullable = false)
    private String titleKo;

    private String titleEn;

    @Column(columnDefinition = "text")
    private String noteKo;

    @Column(columnDefinition = "text")
    private String noteEn;

    @Column(nullable = false)
    private boolean published = true;

    @OneToMany(mappedBy = "inbound")
    private List<Lot> lots = new ArrayList<>();
}
