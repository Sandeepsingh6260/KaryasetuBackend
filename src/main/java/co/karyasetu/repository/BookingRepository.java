package co.karyasetu.repository;

import co.karyasetu.model.Booking;
import co.karyasetu.model.enums.BookingStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingNumber(String bookingNumber);

    List<Booking> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Booking> findByLabourIdOrderByCreatedAtDesc(Long labourId);

    List<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status);

    long countByStatus(BookingStatus status);
}
