package co.karyasetu.dto.response;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashbackOfferResponse {
    private Long id;
    private Long brandId;
    private String brandName;
    private String title;
    private String couponCode;
    private String offerUrl;
    private String termsAndConditions;
    private LocalDate expiryDate;
    private boolean active;
}
