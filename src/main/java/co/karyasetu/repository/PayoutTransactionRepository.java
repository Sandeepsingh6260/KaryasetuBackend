package co.karyasetu.repository;

import co.karyasetu.model.PayoutTransaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PayoutTransactionRepository extends JpaRepository<PayoutTransaction, Long> {
    List<PayoutTransaction> findByLabourIdOrderByCreatedAtDesc(Long labourId);
    List<PayoutTransaction> findByStatusOrderByCreatedAtDesc(String status);
    List<PayoutTransaction> findAllByOrderByCreatedAtDesc();
}
