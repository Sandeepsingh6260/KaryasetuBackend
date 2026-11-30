package co.karyasetu.dto.response;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KycDocDetailResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private String userName;
    private String docType;
    private String status;
    private String fileName;
    private String cloudinaryUrl;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
