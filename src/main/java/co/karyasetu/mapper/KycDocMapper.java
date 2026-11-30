package co.karyasetu.mapper;

import co.karyasetu.dto.response.KycDocDetailResponse;
import co.karyasetu.dto.response.KycDocResponse;
import co.karyasetu.model.KycDoc;
import org.springframework.stereotype.Component;

@Component
public class KycDocMapper {

    public KycDocResponse toKycDocResponse(KycDoc doc) {
        if (doc == null) {
            return null;
        }
        return KycDocResponse.builder()
            .docType(doc.getDocType() != null ? doc.getDocType().name().toLowerCase() : null)
            .status(doc.getStatus() != null ? doc.getStatus().name().toLowerCase() : null)
            .fileName(doc.getFileName())
            .build();
    }

    public KycDocDetailResponse toKycDocDetailResponse(KycDoc doc) {
        if (doc == null) {
            return null;
        }
        return KycDocDetailResponse.builder()
            .id(doc.getId())
            .userId(doc.getUser() != null ? doc.getUser().getId() : null)
            .userEmail(doc.getUser() != null ? doc.getUser().getEmail() : null)
            .userName(doc.getUser() != null ? doc.getUser().getFullName() : null)
            .docType(doc.getDocType() != null ? doc.getDocType().name() : null)
            .status(doc.getStatus() != null ? doc.getStatus().name() : null)
            .fileName(doc.getFileName())
            .cloudinaryUrl(doc.getCloudinaryUrl())
            .remarks(doc.getRemarks())
            .createdAt(doc.getCreatedAt())
            .updatedAt(doc.getUpdatedAt())
            .build();
    }
}
