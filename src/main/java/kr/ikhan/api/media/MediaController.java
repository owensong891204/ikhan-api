package kr.ikhan.api.media;

import jakarta.validation.Valid;
import java.util.List;
import kr.ikhan.api.common.NotFoundException;
import kr.ikhan.api.media.MediaDtos.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class MediaController {
    private final MediaRepository media;
    private final StorageService storage;

    @GetMapping("/v1/pages/{key}/media")
    public List<PublicMedia> pageMedia(@PathVariable String key, @RequestParam(defaultValue = "ko") String locale) {
        return media.findByOwnerTypeAndOwnerKeyOrderBySortOrderAscIdAsc(MediaOwner.PAGE, key).stream()
                .map(m -> PublicMedia.of(m, locale)).toList();
    }

    @GetMapping("/admin/media")
    public List<AdminMedia> list(@RequestParam MediaOwner ownerType, @RequestParam String ownerKey) {
        return media.findByOwnerTypeAndOwnerKeyOrderBySortOrderAscIdAsc(ownerType, ownerKey).stream()
                .map(AdminMedia::of).toList();
    }

    /** 브라우저가 저장소(R2)에 직접 올릴 수 있는 서명 URL 을 발급한다. */
    @PostMapping("/admin/media/upload-url")
    public UploadUrlResponse uploadUrl(@Valid @RequestBody UploadUrlRequest body) {
        return storage.createUploadUrl(body.fileName(), body.contentType());
    }

    @PostMapping("/admin/media")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AdminMedia create(@Valid @RequestBody AdminMedia body) {
        Media m = new Media();
        body.applyTo(m);
        return AdminMedia.of(media.save(m));
    }

    @PutMapping("/admin/media/{id}")
    @Transactional
    public AdminMedia update(@PathVariable Long id, @Valid @RequestBody AdminMedia body) {
        Media m = media.findById(id).orElseThrow(() -> new NotFoundException("media", id));
        body.applyTo(m);
        return AdminMedia.of(m);
    }

    @DeleteMapping("/admin/media/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        media.deleteById(id);
    }
}
