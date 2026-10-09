package co.karyasetu.repository;

import co.karyasetu.model.Service;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {
    List<Service> findByActiveTrueOrderBySortOrderAsc();
    List<Service> findByCategorySlugAndActiveTrueOrderBySortOrderAsc(String categorySlug);
    List<Service> findByCategoryIdAndActiveTrueOrderBySortOrderAsc(String categoryId);
}
