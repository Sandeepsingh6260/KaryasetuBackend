package co.karyasetu.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class KycDocRequest {

    @NotBlank(message = "Document type zaroori hai")
    private String docType;

    @NotBlank(message = "Document status zaroori hai")
    private String status;

    @Size(max = 255)
    private String fileName;

    @Size(max = 500)
    private String cloudinaryUrl;
}
