package kr.ikhan.api.media;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaRepository extends JpaRepository<Media, Long> {
    List<Media> findByOwnerTypeAndOwnerKeyOrderBySortOrderAscIdAsc(MediaOwner ownerType, String ownerKey);

    List<Media> findByOwnerTypeAndOwnerKeyInOrderBySortOrderAscIdAsc(MediaOwner ownerType, Collection<String> keys);
}
