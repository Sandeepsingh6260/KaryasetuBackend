package co.karyasetu.dto.response;

import co.karyasetu.model.enums.CashbackType;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerBrandResponse {
    private Long id;
    private String name;
    private String slug;
    private String logoUrl;
    private String categorySlug;
    private String description;
    private String affiliateBaseUrl;
    private CashbackType cashbackType;
    private BigDecimal cashbackValue;
    private int userSharePercent;
    private String trackingSpeed;
    private int confirmationDays;
    private boolean active;
    private boolean featured;
}
