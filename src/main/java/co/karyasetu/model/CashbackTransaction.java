package co.karyasetu.model;

import co.karyasetu.model.enums.CashbackStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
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
@Table(name = "cashback_transactions")
public class CashbackTransaction extends AuditData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "click_uuid", nullable = false, length = 80)
    private String clickUuid;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", nullable = false)
    private PartnerBrand brand;

    @Column(name = "merchant_order_id", length = 120)
    private String merchantOrderId;

    @Column(name = "order_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal orderAmount = BigDecimal.ZERO;

    @Column(name = "total_commission", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalCommission = BigDecimal.ZERO;

    @Column(name = "user_cashback_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal userCashbackAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CashbackStatus status = CashbackStatus.PENDING;

    @Column(name = "expected_confirm_date")
    private LocalDate expectedConfirmDate;

    @Column(length = 500)
    private String remarks;
}
