package kr.ikhan.api.inquiry;

import jakarta.persistence.*;
import kr.ikhan.api.common.BaseEntity;
import kr.ikhan.api.common.Site;
import lombok.Getter;
import lombok.Setter;

/** 두 사이트의 상담·견적·샘플 요청. */
@Getter
@Setter
@Entity
@Table(name = "inquiries")
public class Inquiry extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Site site;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InquiryType type;

    @Column(nullable = false)
    private String name;

    private String company;

    private String country;

    private String email;

    private String phone;

    private String whatsapp;

    @Column(columnDefinition = "text")
    private String message;

    /** 관심 품목 SKU, 쉼표 구분 */
    @Column(length = 1000)
    private String fabricSkus;

    private String quantity;

    /** 샘플 배송지 */
    @Column(columnDefinition = "text")
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InquiryStatus status = InquiryStatus.NEW;

    /** 내부 메모 */
    @Column(columnDefinition = "text")
    private String memo;
}
