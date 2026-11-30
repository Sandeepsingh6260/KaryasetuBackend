package co.karyasetu.repository;

import co.karyasetu.model.Service;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {
    @EntityGraph(attributePaths = "category")
    List<Service> findByActiveTrueOrderBySortOrderAsc();

    @EntityGraph(attributePaths = "category")
    List<Service> findByCategorySlugAndActiveTrueOrderBySortOrderAsc(String categorySlug);

    @EntityGraph(attributePaths = "category")
    List<Service> findByCategoryIdAndActiveTrueOrderBySortOrderAsc(Long categoryId);

    @Override
    @EntityGraph(attributePaths = "category")
    Optional<Service> findById(Long id);
}
