package co.karyasetu.repository;

import co.karyasetu.model.Dispute;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DisputeRepository extends JpaRepository<Dispute, Long> {
    List<Dispute> findAllByOrderByCreatedAtDesc();
    List<Dispute> findByRaisedByIdOrderByCreatedAtDesc(Long userId);
    List<Dispute> findByStatusOrderByCreatedAtDesc(String status);
}
