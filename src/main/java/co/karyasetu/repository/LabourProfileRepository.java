package co.karyasetu.repository;

import co.karyasetu.model.LabourProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LabourProfileRepository extends JpaRepository<LabourProfile, Long> {

    Optional<LabourProfile> findByUserId(Long userId);

    List<LabourProfile> findByOnlineTrue();

    List<LabourProfile> findByVerifiedTrue();

    @Query("SELECT p FROM LabourProfile p WHERE " +
           "(:category IS NULL OR :category = '' OR LOWER(p.categoryId) = LOWER(:category)) AND " +
           "(:city IS NULL OR :city = '' OR LOWER(p.city) LIKE LOWER(CONCAT('%', :city, '%')) OR LOWER(p.area) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:query IS NULL OR :query = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.skillsCsv) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.about) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:minRating IS NULL OR p.rating >= :minRating) AND " +
           "(:maxDailyRate IS NULL OR p.dailyRate <= :maxDailyRate) AND " +
           "(:verifiedOnly = false OR p.verified = true) AND " +
           "(:onlineOnly = false OR p.online = true)")
    Page<LabourProfile> searchLabourProfiles(
        @Param("category") String category,
        @Param("city") String city,
        @Param("query") String query,
        @Param("minRating") Double minRating,
        @Param("maxDailyRate") Integer maxDailyRate,
        @Param("verifiedOnly") boolean verifiedOnly,
        @Param("onlineOnly") boolean onlineOnly,
        Pageable pageable
    );
}
