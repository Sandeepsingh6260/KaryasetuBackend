package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.KycVerificationRequest;
import co.karyasetu.dto.response.KycDocDetailResponse;
import co.karyasetu.model.UserAccount;
import co.karyasetu.security.SecurityUtils;
import co.karyasetu.service.AdminKycService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/kyc")
@PreAuthorize("hasRole('ADMIN')")
public class AdminKycController {

    private final AdminKycService adminKycService;
    private final SecurityUtils securityUtils;

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<KycDocDetailResponse>>> getPendingDocs() {
        List<KycDocDetailResponse> list = adminKycService.getPendingKycDocs();
        return ResponseEntity.ok(ApiResponse.ok("Pending KYC documents", list));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<KycDocDetailResponse>>> getAllDocs() {
        List<KycDocDetailResponse> list = adminKycService.getAllKycDocs();
        return ResponseEntity.ok(ApiResponse.ok("All KYC documents", list));
    }

    @PutMapping("/{docId}/verify")
    public ResponseEntity<ApiResponse<KycDocDetailResponse>> verifyDoc(
        @PathVariable("docId") Long docId,
        @Valid @RequestBody KycVerificationRequest request
    ) {
        UserAccount admin = securityUtils.getCurrentUser();
        KycDocDetailResponse res = adminKycService.verifyKycDoc(docId, request, admin != null ? admin.getEmail() : "admin@karyasetu.co");
        return ResponseEntity.ok(ApiResponse.ok("KYC status update ho gaya", res));
    }
}
