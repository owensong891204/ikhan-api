package kr.ikhan.api.content;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class SiteContentController {
    private final SiteContentRepository contents;

    public record ContentEntry(String key, String locale, String value) {}

    public record ContentValue(@NotBlank String locale, @NotBlank String value) {}

    /** 요청 언어의 key → value 맵. 해당 언어 값이 없으면 ko 값으로 채운다. */
    @GetMapping("/v1/site-content")
    @Transactional(readOnly = true)
    public Map<String, String> get(@RequestParam(defaultValue = "ko") String locale) {
        Map<String, String> out = new TreeMap<>();
        contents.findByLocale("ko").forEach(c -> out.put(c.getContentKey(), c.getValue()));
        if (!"ko".equals(locale)) {
            contents.findByLocale(locale).forEach(c -> out.put(c.getContentKey(), c.getValue()));
        }
        return out;
    }

    @GetMapping("/admin/site-content")
    @Transactional(readOnly = true)
    public List<ContentEntry> adminList() {
        return contents.findAllByOrderByContentKeyAscLocaleAsc().stream()
                .map(c -> new ContentEntry(c.getContentKey(), c.getLocale(), c.getValue())).toList();
    }

    @PutMapping("/admin/site-content/{key}")
    @Transactional
    public ContentEntry put(@PathVariable String key, @Valid @RequestBody ContentValue body) {
        SiteContent c = contents.findByContentKeyAndLocale(key, body.locale()).orElseGet(() -> {
            SiteContent n = new SiteContent();
            n.setContentKey(key);
            n.setLocale(body.locale());
            return n;
        });
        c.setValue(body.value());
        contents.save(c);
        return new ContentEntry(key, body.locale(), body.value());
    }
}
