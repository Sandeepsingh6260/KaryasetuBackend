package co.karyasetu.service.impl;

import co.karyasetu.dto.request.PaymentInitiateRequest;
import co.karyasetu.dto.request.PaymentVerifyRequest;
import co.karyasetu.dto.response.PaymentResponse;
import co.karyasetu.exception.NotFoundException;
import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.mapper.PaymentMapper;
import co.karyasetu.model.Booking;
import co.karyasetu.model.Notification;
import co.karyasetu.model.Payment;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.enums.PaymentMethod;
import co.karyasetu.model.enums.PaymentStatus;
import co.karyasetu.repository.BookingRepository;
import co.karyasetu.repository.NotificationRepository;
import co.karyasetu.repository.PaymentRepository;
import co.karyasetu.service.PaymentService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final NotificationRepository notificationRepository;
    private final PaymentMapper paymentMapper;

    @Override
    @Transactional
    public PaymentResponse initiatePayment(UserAccount customer, PaymentInitiateRequest request) {
        if (customer == null) throw new UnauthorizedException("Login zaroori hai");

        Booking booking = bookingRepository.findById(request.getBookingId())
            .orElseThrow(() -> new NotFoundException("Booking nahi mili"));

        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        int total = booking.getTotalAmount();
        int comm = booking.getPlatformFee();
        int payout = total - comm;

        PaymentMethod method = PaymentMethod.UPI;
        if (request.getPaymentMethod() != null) {
            try {
                method = PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase());
            } catch (Exception ignored) {}
        }

        Payment payment = Payment.builder()
            .transactionId(txnId)
            .booking(booking)
            .customer(customer)
            .amount(total)
            .platformCommission(comm)
            .labourPayout(payout)
            .paymentMethod(method)
            .status(PaymentStatus.PENDING)
            .build();

        Payment saved = paymentRepository.save(payment);
        PaymentResponse response = paymentMapper.toResponse(saved);
        response.setRazorpayOrderId("order_" + saved.getTransactionId().replace("-", ""));
        response.setAmountInPaise((long) total * 100L);
        return response;
    }

    @Override
    @Transactional
    public PaymentResponse verifyPayment(UserAccount customer, PaymentVerifyRequest request) {
        if (customer == null) throw new UnauthorizedException("Login zaroori hai");

        Payment payment = null;
        if (request.getTransactionId() != null && !request.getTransactionId().trim().isEmpty()) {
            payment = paymentRepository.findByTransactionId(request.getTransactionId().trim()).orElse(null);
        }
        if (payment == null && request.getBookingId() != null) {
            payment = paymentRepository.findByBookingId(request.getBookingId()).orElse(null);
        }
        if (payment == null && request.getRazorpayOrderId() != null) {
            String rOrderId = request.getRazorpayOrderId().trim();
            payment = paymentRepository.findAll().stream()
                .filter(p -> ("order_" + p.getTransactionId().replace("-", "")).equalsIgnoreCase(rOrderId))
                .findFirst().orElse(null);
        }
        if (payment == null) {
            throw new NotFoundException("Transaction record nahi mila");
        }

        boolean success = !"FAILED".equalsIgnoreCase(request.getStatus());
        payment.setStatus(success ? PaymentStatus.COMPLETED : PaymentStatus.FAILED);
        String ref = request.getRazorpayPaymentId() != null ? request.getRazorpayPaymentId() :
                     (request.getGatewayPaymentId() != null ? request.getGatewayPaymentId() : "PAY-RZP-" + System.currentTimeMillis());
        payment.setGatewayReference(ref);
        payment.setPaymentTime(LocalDateTime.now());

        if (success) {
            Booking booking = payment.getBooking();
            booking.setPaid(true);
            bookingRepository.save(booking);

            // Notify Labourer & Customer
            notificationRepository.save(Notification.builder()
                .user(payment.getBooking().getLabour())
                .title("Payment Praapt Hua! (₹" + payment.getLabourPayout() + ")")
                .message("Booking #" + booking.getBookingNumber() + " ke liye ₹" + payment.getLabourPayout() + " ka payment safe ledger mein jama ho gaya hai.")
                .type("PAYMENT")
                .linkUrl("/bookings")
                .build());

            notificationRepository.save(Notification.builder()
                .user(customer)
                .title("Payment Successful! (₹" + payment.getAmount() + ")")
                .message("Aapka payment safe escrow ledger mein receive ho gaya hai. Invoice download kar sakte hain.")
                .type("PAYMENT")
                .linkUrl("/bookings")
                .build());
        }

        Payment saved = paymentRepository.save(payment);
        log.info("Payment txn={} status updated to {}", payment.getTransactionId(), payment.getStatus());
        return paymentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(UserAccount customer) {
        if (customer == null) throw new UnauthorizedException("Login zaroori hai");
        return paymentRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
            .stream().map(paymentMapper::toResponse).toList();
    }
}
