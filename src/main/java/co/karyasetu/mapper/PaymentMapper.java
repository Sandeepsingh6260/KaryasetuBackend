package co.karyasetu.mapper;

import co.karyasetu.dto.response.PaymentResponse;
import co.karyasetu.model.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(Payment payment) {
        if (payment == null) {
            return null;
        }
        return PaymentResponse.builder()
            .id(payment.getId())
            .transactionId(payment.getTransactionId())
            .bookingId(payment.getBooking() != null ? payment.getBooking().getId() : null)
            .bookingNumber(payment.getBooking() != null ? payment.getBooking().getBookingNumber() : null)
            .amount(payment.getAmount())
            .platformCommission(payment.getPlatformCommission())
            .labourPayout(payment.getLabourPayout())
            .paymentMethod(payment.getPaymentMethod() != null ? payment.getPaymentMethod().name() : "UPI")
            .status(payment.getStatus() != null ? payment.getStatus().name() : "PENDING")
            .gatewayReference(payment.getGatewayReference())
            .paymentTime(payment.getPaymentTime())
            .createdAt(payment.getCreatedAt())
            .build();
    }
}
