package kr.ikhan.api.fabric;

import java.util.Optional;
import kr.ikhan.api.common.Site;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FabricRepository extends JpaRepository<Fabric, Long> {
    Optional<Fabric> findBySku(String sku);

    @Query("""
            select f from Fabric f join fetch f.material m
            where f.status <> kr.ikhan.api.fabric.FabricStatus.HIDDEN
              and (:domesticOnly = false or f.showDomestic = true)
              and (:exportOnly = false or f.showExport = true)
              and (:material is null or m.code = :material)
              and (cast(:color as String) is null or lower(f.colors) like lower(concat('%', cast(:color as String), '%')))
            """)
    Page<Fabric> searchPublic(@Param("domesticOnly") boolean domesticOnly, @Param("exportOnly") boolean exportOnly,
            @Param("material") String material, @Param("color") String color, Pageable pageable);

    default Page<Fabric> searchPublic(Site site, String material, String color, Pageable pageable) {
        return searchPublic(site == Site.DOMESTIC, site == Site.EXPORT, material, color, pageable);
    }
}
