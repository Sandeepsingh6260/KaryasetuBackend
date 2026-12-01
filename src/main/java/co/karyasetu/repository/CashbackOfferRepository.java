package co.karyasetu.repository;

import co.karyasetu.model.CashbackOffer;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CashbackOfferRepository extends JpaRepository<CashbackOffer, Long> {
    @EntityGraph(attributePaths = "brand")
    List<CashbackOffer> findByBrandIdAndActiveTrueOrderByExpiryDateAsc(Long brandId);

    @EntityGraph(attributePaths = "brand")
    List<CashbackOffer> findByActiveTrueOrderByExpiryDateAsc();

    @EntityGraph(attributePaths = "brand")
    List<CashbackOffer> findAllByOrderByCreatedAtDesc();
}
