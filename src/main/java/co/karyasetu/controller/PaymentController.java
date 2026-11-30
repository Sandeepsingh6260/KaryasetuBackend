package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.PaymentInitiateRequest;
import co.karyasetu.dto.request.PaymentVerifyRequest;
import co.karyasetu.dto.response.PaymentResponse;
import co.karyasetu.model.UserAccount;
import co.karyasetu.security.SecurityUtils;
import co.karyasetu.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final SecurityUtils securityUtils;

    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
        @Valid @RequestBody PaymentInitiateRequest request
    ) {
        UserAccount customer = securityUtils.getCurrentUser();
        PaymentResponse res = paymentService.initiatePayment(customer, request);
        return ResponseEntity.ok(ApiResponse.ok("Payment transaction shuru kiya gaya", res));
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<PaymentResponse>> verifyPayment(
        @Valid @RequestBody PaymentVerifyRequest request
    ) {
        UserAccount customer = securityUtils.getCurrentUser();
        PaymentResponse res = paymentService.verifyPayment(customer, request);
        return ResponseEntity.ok(ApiResponse.ok("Payment safaltapoorvak verify ho gaya", res));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getMyPayments() {
        UserAccount customer = securityUtils.getCurrentUser();
        List<PaymentResponse> list = paymentService.getMyPayments(customer);
        return ResponseEntity.ok(ApiResponse.ok("Aapke payment records", list));
    }
}
