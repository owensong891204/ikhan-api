package kr.ikhan.api.inquiry;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import kr.ikhan.api.common.NotFoundException;
import kr.ikhan.api.common.PageResponse;
import kr.ikhan.api.common.Site;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class InquiryController {
    private final InquiryRepository inquiries;
    private final InquiryNotifier notifier;

    /** 공개 폼 입력. website 는 스팸봇 차단용 숨김 필드(honeypot): 값이 있으면 버린다. */
    public record InquiryForm(
            @NotNull Site site,
            @NotNull InquiryType type,
            @NotBlank @Size(max = 100) String name,
            @Size(max = 200) String company,
            @Size(max = 100) String country,
            @Email @Size(max = 200) String email,
            @Size(max = 50) String phone,
            @Size(max = 50) String whatsapp,
            @Size(max = 5000) String message,
            @Size(max = 1000) String fabricSkus,
            @Size(max = 200) String quantity,
            @Size(max = 1000) String shippingAddress,
            String website) {}

    public record Accepted(Long id) {}

    public record AdminInquiry(Long id, Site site, InquiryType type, String name, String company, String country,
            String email, String phone, String whatsapp, String message, String fabricSkus, String quantity,
            String shippingAddress, InquiryStatus status, String memo, Instant createdAt) {
        static AdminInquiry of(Inquiry i) {
            return new AdminInquiry(i.getId(), i.getSite(), i.getType(), i.getName(), i.getCompany(), i.getCountry(),
                    i.getEmail(), i.getPhone(), i.getWhatsapp(), i.getMessage(), i.getFabricSkus(), i.getQuantity(),
                    i.getShippingAddress(), i.getStatus(), i.getMemo(), i.getCreatedAt());
        }
    }

    public record InquiryPatch(InquiryStatus status, String memo) {}

    @PostMapping("/v1/inquiries")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Accepted submit(@Valid @RequestBody InquiryForm form) {
        if (form.website() != null && !form.website().isBlank()) {
            return new Accepted(null);
        }
        boolean hasContact = notBlank(form.email()) || notBlank(form.phone()) || notBlank(form.whatsapp());
        if (!hasContact) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email, phone or whatsapp is required");
        }
        Inquiry i = new Inquiry();
        i.setSite(form.site());
        i.setType(form.type());
        i.setName(form.name());
        i.setCompany(form.company());
        i.setCountry(form.country());
        i.setEmail(form.email());
        i.setPhone(form.phone());
        i.setWhatsapp(form.whatsapp());
        i.setMessage(form.message());
        i.setFabricSkus(form.fabricSkus());
        i.setQuantity(form.quantity());
        i.setShippingAddress(form.shippingAddress());
        inquiries.save(i);
        notifier.notifyNew(i);
        return new Accepted(i.getId());
    }

    @GetMapping("/admin/inquiries")
    @Transactional(readOnly = true)
    public PageResponse<AdminInquiry> list(@RequestParam(required = false) InquiryStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        return PageResponse.of(status == null ? inquiries.findAll(p) : inquiries.findByStatus(status, p),
                AdminInquiry::of);
    }

    @PatchMapping("/admin/inquiries/{id}")
    @Transactional
    public AdminInquiry patch(@PathVariable Long id, @RequestBody InquiryPatch body) {
        Inquiry i = inquiries.findById(id).orElseThrow(() -> new NotFoundException("inquiry", id));
        if (body.status() != null) {
            i.setStatus(body.status());
        }
        if (body.memo() != null) {
            i.setMemo(body.memo());
        }
        return AdminInquiry.of(i);
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }
}
