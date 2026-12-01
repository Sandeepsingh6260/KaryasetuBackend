package co.karyasetu.repository;

import co.karyasetu.model.PartnerBrand;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartnerBrandRepository extends JpaRepository<PartnerBrand, Long> {
    Optional<PartnerBrand> findBySlug(String slug);
    List<PartnerBrand> findByActiveTrueOrderByFeaturedDescNameAsc();
    List<PartnerBrand> findByCategorySlugIgnoreCaseAndActiveTrueOrderByFeaturedDescNameAsc(String categorySlug);
    List<PartnerBrand> findAllByOrderByFeaturedDescNameAsc();
}
