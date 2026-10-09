package co.karyasetu.repository;

import co.karyasetu.model.LabourAvailability;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LabourAvailabilityRepository extends JpaRepository<LabourAvailability, Long> {
    List<LabourAvailability> findByLabourIdAndActiveTrue(Long labourId);
    List<LabourAvailability> findByLabourId(Long labourId);
}
