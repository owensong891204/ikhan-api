package kr.ikhan.api.inbound;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InboundRepository extends JpaRepository<Inbound, Long> {
    List<Inbound> findByPublishedTrueOrderByArrivedOnDescIdDesc(Pageable pageable);

    List<Inbound> findAllByOrderByArrivedOnDescIdDesc();
}
