package co.karyasetu.dto.response;

import java.time.LocalDateTime;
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
public class PaymentResponse {
    private Long id;
    private String transactionId;
    private Long bookingId;
    private String bookingNumber;
    private int amount;
    private int platformCommission;
    private int labourPayout;
    private String paymentMethod;
    private String status;
    private String gatewayReference;
    private String razorpayOrderId;
    private Long amountInPaise;
    private LocalDateTime paymentTime;
    private LocalDateTime createdAt;
}
