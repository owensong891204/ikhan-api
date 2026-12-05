package kr.ikhan.api.content;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteContentRepository extends JpaRepository<SiteContent, Long> {
    List<SiteContent> findByLocale(String locale);

    Optional<SiteContent> findByContentKeyAndLocale(String contentKey, String locale);

    List<SiteContent> findAllByOrderByContentKeyAscLocaleAsc();
}
