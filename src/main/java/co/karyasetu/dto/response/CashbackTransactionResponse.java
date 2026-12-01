package co.karyasetu.dto.response;

import co.karyasetu.model.enums.CashbackStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashbackTransactionResponse {
    private Long id;
    private String clickUuid;
    private Long userId;
    private String userEmail;
    private String brandName;
    private String brandLogoUrl;
    private String merchantOrderId;
    private BigDecimal orderAmount;
    private BigDecimal totalCommission;
    private BigDecimal userCashbackAmount;
    private CashbackStatus status;
    private LocalDate expectedConfirmDate;
    private String remarks;
    private LocalDateTime createdAt;
}
