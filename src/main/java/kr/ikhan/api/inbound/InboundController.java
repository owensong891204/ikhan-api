package kr.ikhan.api.inbound;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import kr.ikhan.api.common.Locales;
import kr.ikhan.api.common.NotFoundException;
import kr.ikhan.api.media.MediaDtos.PublicMedia;
import kr.ikhan.api.media.MediaOwner;
import kr.ikhan.api.media.MediaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InboundController {
    private final InboundRepository inbounds;
    private final MediaRepository media;

    public record FabricRef(String sku, String name) {}

    public record PublicInbound(Long id, LocalDate arrivedOn, String title, String note, List<FabricRef> fabrics,
            List<PublicMedia> media) {}

    public record AdminInbound(Long id, @NotNull LocalDate arrivedOn, @NotBlank String titleKo, String titleEn,
            String noteKo, String noteEn, boolean published) {
        static AdminInbound of(Inbound i) {
            return new AdminInbound(i.getId(), i.getArrivedOn(), i.getTitleKo(), i.getTitleEn(), i.getNoteKo(),
                    i.getNoteEn(), i.isPublished());
        }

        void applyTo(Inbound i) {
            i.setArrivedOn(arrivedOn);
            i.setTitleKo(titleKo);
            i.setTitleEn(titleEn);
            i.setNoteKo(noteKo);
            i.setNoteEn(noteEn);
            i.setPublished(published);
        }
    }

    @GetMapping("/v1/inbounds")
    public List<PublicInbound> recent(@RequestParam(defaultValue = "6") int limit,
            @RequestParam(defaultValue = "ko") String locale) {
        return inbounds.findByPublishedTrueOrderByArrivedOnDescIdDesc(PageRequest.of(0, Math.min(limit, 50)))
                .stream().map(i -> new PublicInbound(i.getId(), i.getArrivedOn(),
                        Locales.pick(locale, i.getTitleKo(), i.getTitleEn()),
                        Locales.pick(locale, i.getNoteKo(), i.getNoteEn()),
                        i.getLots().stream().map(l -> l.getFabric()).distinct()
                                .map(f -> new FabricRef(f.getSku(), Locales.pick(locale, f.getNameKo(), f.getNameEn())))
                                .toList(),
                        media.findByOwnerTypeAndOwnerKeyOrderBySortOrderAscIdAsc(MediaOwner.INBOUND,
                                String.valueOf(i.getId())).stream().map(m -> PublicMedia.of(m, locale)).toList()))
                .toList();
    }

    @GetMapping("/admin/inbounds")
    public List<AdminInbound> adminList() {
        return inbounds.findAllByOrderByArrivedOnDescIdDesc().stream().map(AdminInbound::of).toList();
    }

    @PostMapping("/admin/inbounds")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AdminInbound create(@Valid @RequestBody AdminInbound body) {
        Inbound i = new Inbound();
        body.applyTo(i);
        return AdminInbound.of(inbounds.save(i));
    }

    @PutMapping("/admin/inbounds/{id}")
    @Transactional
    public AdminInbound update(@PathVariable Long id, @Valid @RequestBody AdminInbound body) {
        Inbound i = inbounds.findById(id).orElseThrow(() -> new NotFoundException("inbound", id));
        body.applyTo(i);
        return AdminInbound.of(i);
    }

    @DeleteMapping("/admin/inbounds/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long id) {
        inbounds.deleteById(id);
    }
}
