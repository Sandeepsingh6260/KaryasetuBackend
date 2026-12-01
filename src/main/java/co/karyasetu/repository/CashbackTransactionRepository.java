package co.karyasetu.repository;

import co.karyasetu.model.CashbackTransaction;
import co.karyasetu.model.enums.CashbackStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CashbackTransactionRepository extends JpaRepository<CashbackTransaction, Long> {
    @EntityGraph(attributePaths = {"brand", "user"})
    List<CashbackTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"brand", "user"})
    List<CashbackTransaction> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"brand", "user"})
    Optional<CashbackTransaction> findById(Long id);

    Optional<CashbackTransaction> findByClickUuidAndMerchantOrderId(String clickUuid, String merchantOrderId);

    boolean existsByClickUuidAndMerchantOrderId(String clickUuid, String merchantOrderId);

    long countByStatus(CashbackStatus status);
}
