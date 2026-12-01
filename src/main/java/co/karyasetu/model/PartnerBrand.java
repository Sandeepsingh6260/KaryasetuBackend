package co.karyasetu.model;

import co.karyasetu.model.enums.CashbackType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "partner_brands")
public class PartnerBrand extends AuditData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "category_slug", nullable = false, length = 80)
    private String categorySlug;

    @Column(length = 1000)
    private String description;

    @Column(name = "affiliate_base_url", nullable = false, length = 1000)
    private String affiliateBaseUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "cashback_type", nullable = false, length = 20)
    @Builder.Default
    private CashbackType cashbackType = CashbackType.PERCENTAGE;

    @Column(name = "cashback_value", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal cashbackValue = BigDecimal.ZERO;

    @Column(name = "user_share_percent", nullable = false)
    @Builder.Default
    private int userSharePercent = 60;

    @Column(name = "tracking_speed", length = 100)
    @Builder.Default
    private String trackingSpeed = "Tracks in 24 hrs";

    @Column(name = "confirmation_days", nullable = false)
    @Builder.Default
    private int confirmationDays = 30;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "is_featured", nullable = false)
    @Builder.Default
    private boolean featured = false;
}
