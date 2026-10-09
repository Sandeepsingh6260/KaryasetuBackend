package co.karyasetu.repository;

import co.karyasetu.model.KycDoc;
import co.karyasetu.model.enums.KycDocStatus;
import co.karyasetu.model.enums.KycDocType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KycDocRepository extends JpaRepository<KycDoc, Long> {

    List<KycDoc> findByUserId(Long userId);

    Optional<KycDoc> findByUserIdAndDocType(Long userId, KycDocType docType);

    List<KycDoc> findByStatus(KycDocStatus status);

    List<KycDoc> findByStatusIn(List<KycDocStatus> statuses);
}
