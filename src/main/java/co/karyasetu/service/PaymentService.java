package co.karyasetu.service;

import co.karyasetu.dto.request.PaymentInitiateRequest;
import co.karyasetu.dto.request.PaymentVerifyRequest;
import co.karyasetu.dto.response.PaymentResponse;
import co.karyasetu.model.UserAccount;
import java.util.List;

public interface PaymentService {
    PaymentResponse initiatePayment(UserAccount customer, PaymentInitiateRequest request);
    PaymentResponse verifyPayment(UserAccount customer, PaymentVerifyRequest request);
    List<PaymentResponse> getMyPayments(UserAccount customer);
}
