package co.karyasetu.repository;

import co.karyasetu.model.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByLabourIdOrderByCreatedAtDesc(Long labourId);

    List<Review> findByBookingId(Long bookingId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.labour.id = :labourId")
    Double calculateAverageRatingForLabour(@Param("labourId") Long labourId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.labour.id = :labourId")
    long countReviewsForLabour(@Param("labourId") Long labourId);
}
