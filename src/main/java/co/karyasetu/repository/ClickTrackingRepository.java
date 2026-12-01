package co.karyasetu.repository;

import co.karyasetu.model.ClickTracking;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClickTrackingRepository extends JpaRepository<ClickTracking, Long> {
    @EntityGraph(attributePaths = {"brand", "user", "offer"})
    Optional<ClickTracking> findByClickUuid(String clickUuid);

    @EntityGraph(attributePaths = {"brand", "offer"})
    List<ClickTracking> findByUserIdOrderByClickedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"brand", "user", "offer"})
    List<ClickTracking> findTop100ByOrderByClickedAtDesc();

    long countByUserId(Long userId);
}
