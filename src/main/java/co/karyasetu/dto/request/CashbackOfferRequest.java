package co.karyasetu.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashbackOfferRequest {
    @NotNull(message = "Brand ID is required")
    private Long brandId;
    @NotBlank(message = "Offer title is required")
    private String title;
    private String couponCode;
    private String offerUrl;
    private String termsAndConditions;
    private LocalDate expiryDate;
    @Builder.Default
    private Boolean active = true;
}
