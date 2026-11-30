package co.karyasetu.dto.request;

import co.karyasetu.model.enums.KycDocStatus;
import jakarta.validation.constraints.NotNull;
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
public class KycVerificationRequest {

    @NotNull(message = "Verification status zaroori hai (VERIFIED ya REJECTED)")
    private KycDocStatus status;

    @Size(max = 500, message = "Remarks max 500 characters ho sakte hain")
    private String remarks;
}
