package co.karyasetu.repository;

import co.karyasetu.model.Payment;
import co.karyasetu.model.enums.PaymentStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByTransactionId(String transactionId);

    Optional<Payment> findByBookingId(Long bookingId);

    List<Payment> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'COMPLETED'")
    long calculateTotalGmv();

    @Query("SELECT COALESCE(SUM(p.platformCommission), 0) FROM Payment p WHERE p.status = 'COMPLETED'")
    long calculateTotalRevenue();
}
