package co.karyasetu.dto.request;

import jakarta.validation.constraints.DecimalMin;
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
public class CashbackTransactionWebhookRequest {
    @NotBlank(message = "clickUuid is required")
    private String clickUuid;

    @NotBlank(message = "merchantOrderId is required")
    private String merchantOrderId;

    @NotNull(message = "orderAmount is required")
    @DecimalMin(value = "0.01", message = "orderAmount must be positive")
    private BigDecimal orderAmount;

    @NotNull(message = "totalCommission is required")
    @DecimalMin(value = "0.01", message = "totalCommission must be positive")
    private BigDecimal totalCommission;
}
