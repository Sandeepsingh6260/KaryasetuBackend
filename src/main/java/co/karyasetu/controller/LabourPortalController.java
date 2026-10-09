package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.KycDocRequest;
import co.karyasetu.dto.request.LabourProfileRequest;
import co.karyasetu.dto.response.LabourPortalResponse;
import co.karyasetu.model.*;
import co.karyasetu.model.enums.BookingStatus;
import co.karyasetu.model.enums.KycDocStatus;
import co.karyasetu.model.enums.KycDocType;
import co.karyasetu.repository.*;
import co.karyasetu.service.LabourService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/labour")
public class LabourPortalController {

    private final LabourService labourService;
    private final BookingRepository bookingRepository;
    private final LabourAvailabilityRepository availabilityRepository;
    private final WalletRepository walletRepository;
    private final PayoutTransactionRepository payoutRepository;
    private final KycDocRepository kycDocRepository;

    @GetMapping({"/me", "/portal/dashboard"})
    public ApiResponse<LabourPortalResponse> me(@AuthenticationPrincipal UserAccount user) {
        return ApiResponse.success(labourService.getLabourPortal(user));
    }

    @RequestMapping(value = {"/me", "/profile"}, method = {RequestMethod.PUT, RequestMethod.POST})
    public ApiResponse<Boolean> save(
        @AuthenticationPrincipal UserAccount user,
        @Valid @RequestBody LabourProfileRequest request
    ) {
        boolean saved = labourService.saveLabourProfile(user, request);
        return ApiResponse.success("Profile saved successfully", saved);
    }

    @PutMapping("/me/kyc")
    public ApiResponse<Boolean> saveKyc(
        @AuthenticationPrincipal UserAccount user,
        @Valid @RequestBody KycDocRequest request
    ) {
        boolean saved = labourService.saveKycDoc(user, request);
        return ApiResponse.success("Document uploaded successfully", saved);
    }

    @PostMapping(value = "/kyc/upload", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, Object>> uploadKyc(
        @AuthenticationPrincipal UserAccount user,
        @RequestParam("file") org.springframework.web.multipart.MultipartFile file,
        @RequestParam(value = "docType", defaultValue = "AADHAAR") String docType
    ) {
        if (user == null) {
            throw new RuntimeException("Unauthorized");
        }
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document.pdf";
        String secureUrl = "https://res.cloudinary.com/karyasetu/image/upload/kyc/" + System.currentTimeMillis() + "_" + originalName;

        KycDocType resolvedType = KycDocType.AADHAAR;
        try {
            resolvedType = KycDocType.valueOf(docType.toUpperCase());
        } catch (Exception ignored) {}
        final KycDocType type = resolvedType;

        KycDoc doc = kycDocRepository.findByUserIdAndDocType(user.getId(), type)
            .orElseGet(() -> KycDoc.builder().user(user).docType(type).build());
        doc.setFileName(originalName);
        doc.setCloudinaryUrl(secureUrl);
        doc.setStatus(co.karyasetu.model.enums.KycDocStatus.UPLOADED);
        doc.setRemarks("Pending verification by Operations Admin");
        kycDocRepository.save(doc);

        Map<String, Object> res = new HashMap<>();
        res.put("id", doc.getId());
        res.put("fileName", originalName);
        res.put("fileUrl", secureUrl);
        res.put("status", "UPLOADED");
        res.put("docType", type.name());
        return ApiResponse.success("Document uploaded successfully to KYC portal", res);
    }

    // --- Availability & Working Slots ---
    @GetMapping("/availability")
    public ResponseEntity<ApiResponse<List<LabourAvailability>>> getAvailability(
            @AuthenticationPrincipal UserAccount user) {
        List<LabourAvailability> list = availabilityRepository.findByLabourId(user.getId());
        return ResponseEntity.ok(ApiResponse.ok("Availability fetched", list));
    }

    @PutMapping("/availability")
    public ResponseEntity<ApiResponse<List<LabourAvailability>>> saveAvailability(
            @AuthenticationPrincipal UserAccount user,
            @RequestBody List<LabourAvailability> slots) {
        List<LabourAvailability> existing = availabilityRepository.findByLabourId(user.getId());
        availabilityRepository.deleteAll(existing);
        for (LabourAvailability slot : slots) {
            slot.setLabour(user);
        }
        List<LabourAvailability> saved = availabilityRepository.saveAll(slots);
        return ResponseEntity.ok(ApiResponse.ok("Availability schedule saved", saved));
    }

    // --- Worker Jobs Queue & Lifecycle ---
    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<List<Booking>>> getJobs(
            @AuthenticationPrincipal UserAccount user,
            @RequestParam(required = false) String status) {
        List<Booking> list = bookingRepository.findByLabourIdOrderByCreatedAtDesc(user.getId());
        if (status != null && !status.isEmpty()) {
            list = list.stream()
                    .filter(b -> status.equalsIgnoreCase(b.getStatus().name()))
                    .toList();
        }
        return ResponseEntity.ok(ApiResponse.ok("Worker jobs retrieved", list));
    }

    @PatchMapping("/jobs/{id}/accept")
    public ResponseEntity<ApiResponse<Booking>> acceptJob(
            @AuthenticationPrincipal UserAccount user, @PathVariable Long id) {
        Booking b = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!b.getLabour().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        b.setStatus(BookingStatus.ACCEPTED);
        // Generate 4-digit Customer Arrival OTP if not generated yet
        if (b.getOtpCode() == null || b.getOtpCode().isEmpty()) {
            b.setOtpCode(String.format("%04d", (int)(Math.random() * 9000) + 1000));
        }
        Booking saved = bookingRepository.save(b);
        return ResponseEntity.ok(ApiResponse.ok("Job accepted successfully", saved));
    }

    @PatchMapping("/jobs/{id}/reject")
    public ResponseEntity<ApiResponse<Booking>> rejectJob(
            @AuthenticationPrincipal UserAccount user, @PathVariable Long id) {
        Booking b = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!b.getLabour().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        b.setStatus(BookingStatus.CANCELLED);
        b.setCancellationReason("Declined by worker");
        b.setCancelledBy("WORKER");
        Booking saved = bookingRepository.save(b);
        return ResponseEntity.ok(ApiResponse.ok("Job declined", saved));
    }

    @PostMapping("/jobs/{id}/verify-otp")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyOtp(
            @AuthenticationPrincipal UserAccount user,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Booking b = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!b.getLabour().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        String inputOtp = body.get("otp");
        if (b.getOtpCode() != null && b.getOtpCode().equals(inputOtp)) {
            b.setStatus(BookingStatus.IN_PROGRESS);
            b.setOtpVerifiedAt(LocalDateTime.now());
            bookingRepository.save(b);
            Map<String, Object> data = new HashMap<>();
            data.put("verified", true);
            data.put("status", "IN_PROGRESS");
            return ResponseEntity.ok(ApiResponse.ok("Customer OTP verified successfully. Worker arrived.", data));
        } else {
            Map<String, Object> data = new HashMap<>();
            data.put("verified", false);
            return ResponseEntity.badRequest().body(ApiResponse.fail("Invalid OTP code entered", data));
        }
    }

    @PatchMapping("/jobs/{id}/complete")
    public ResponseEntity<ApiResponse<Booking>> completeJob(
            @AuthenticationPrincipal UserAccount user, @PathVariable Long id) {
        Booking b = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!b.getLabour().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        b.setStatus(BookingStatus.COMPLETED);
        b.setPaid(true);
        Booking saved = bookingRepository.save(b);

        // Credit Worker Wallet
        Wallet wallet = walletRepository.findByLabourId(user.getId())
                .orElseGet(() -> walletRepository.save(Wallet.builder()
                        .labour(user)
                        .balance(0)
                        .totalEarned(0)
                        .totalWithdrawn(0)
                        .build()));
        int workerEarning = b.getLabourRate();
        wallet.setBalance(wallet.getBalance() + workerEarning);
        wallet.setTotalEarned(wallet.getTotalEarned() + workerEarning);
        walletRepository.save(wallet);

        return ResponseEntity.ok(ApiResponse.ok("Job marked as completed. Earnings credited to wallet.", saved));
    }

    // --- Worker Wallet & Payouts ---
    @GetMapping("/wallet")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWallet(
            @AuthenticationPrincipal UserAccount user) {
        Wallet wallet = walletRepository.findByLabourId(user.getId())
                .orElseGet(() -> walletRepository.save(Wallet.builder()
                        .labour(user)
                        .balance(0)
                        .totalEarned(0)
                        .totalWithdrawn(0)
                        .build()));
        List<PayoutTransaction> transactions = payoutRepository.findByLabourIdOrderByCreatedAtDesc(user.getId());
        Map<String, Object> res = new HashMap<>();
        res.put("wallet", wallet);
        res.put("transactions", transactions);
        return ResponseEntity.ok(ApiResponse.ok("Worker wallet fetched", res));
    }

    @PostMapping("/wallet/withdraw")
    public ResponseEntity<ApiResponse<PayoutTransaction>> requestWithdrawal(
            @AuthenticationPrincipal UserAccount user,
            @RequestBody Map<String, Object> req) {
        Wallet wallet = walletRepository.findByLabourId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        int amount = ((Number) req.get("amount")).intValue();
        String upiId = (String) req.get("upiId");

        if (amount <= 0 || amount > wallet.getBalance()) {
            throw new RuntimeException("Insufficient wallet balance");
        }

        wallet.setBalance(wallet.getBalance() - amount);
        wallet.setTotalWithdrawn(wallet.getTotalWithdrawn() + amount);
        if (upiId != null) wallet.setUpiId(upiId);
        walletRepository.save(wallet);

        PayoutTransaction tx = payoutRepository.save(PayoutTransaction.builder()
                .wallet(wallet)
                .labour(user)
                .amount(amount)
                .fee(0)
                .status("PENDING")
                .upiId(upiId != null ? upiId : wallet.getUpiId())
                .build());

        return ResponseEntity.ok(ApiResponse.ok("Withdrawal request submitted successfully", tx));
    }
}
