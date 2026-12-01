package co.karyasetu.dto.request;

import co.karyasetu.model.enums.CashbackType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerBrandRequest {
    @NotBlank(message = "Brand name is required")
    private String name;
    private String slug;
    private String logoUrl;
    @NotBlank(message = "Category slug is required")
    private String categorySlug;
    private String description;
    @NotBlank(message = "Affiliate base URL is required")
    private String affiliateBaseUrl;
    @Builder.Default
    private CashbackType cashbackType = CashbackType.PERCENTAGE;
    @NotNull(message = "Cashback value is required")
    private BigDecimal cashbackValue;
    @Builder.Default
    private Integer userSharePercent = 60;
    @Builder.Default
    private String trackingSpeed = "Tracks in 24 hrs";
    @Builder.Default
    private Integer confirmationDays = 30;
    @Builder.Default
    private Boolean active = true;
    @Builder.Default
    private Boolean featured = false;
}
