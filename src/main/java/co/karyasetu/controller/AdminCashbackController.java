package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.CashbackActionRequest;
import co.karyasetu.dto.request.CashbackOfferRequest;
import co.karyasetu.dto.request.CashbackTransactionWebhookRequest;
import co.karyasetu.dto.request.PartnerBrandRequest;
import co.karyasetu.dto.response.CashbackOfferResponse;
import co.karyasetu.dto.response.CashbackTransactionResponse;
import co.karyasetu.dto.response.PartnerBrandResponse;
import co.karyasetu.service.CashbackService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/cashback")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminCashbackController {

    private final CashbackService cashbackService;

    @GetMapping("/brands")
    public ResponseEntity<ApiResponse<List<PartnerBrandResponse>>> getAllBrands() {
        return ResponseEntity.ok(ApiResponse.ok("All partner brands", cashbackService.getAllBrands()));
    }

    @PostMapping("/brands")
    public ResponseEntity<ApiResponse<PartnerBrandResponse>> createBrand(
        @Valid @RequestBody PartnerBrandRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Partner brand created", cashbackService.createBrand(request)));
    }

    @PutMapping("/brands/{id}")
    public ResponseEntity<ApiResponse<PartnerBrandResponse>> updateBrand(
        @PathVariable("id") Long id,
        @Valid @RequestBody PartnerBrandRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Partner brand updated", cashbackService.updateBrand(id, request)));
    }

    @GetMapping("/offers")
    public ResponseEntity<ApiResponse<List<CashbackOfferResponse>>> getAllOffers() {
        return ResponseEntity.ok(ApiResponse.ok("All cashback offers", cashbackService.getAllOffers()));
    }

    @PostMapping("/offers")
    public ResponseEntity<ApiResponse<CashbackOfferResponse>> createOffer(
        @Valid @RequestBody CashbackOfferRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Cashback offer created", cashbackService.createOffer(request)));
    }

    @PutMapping("/offers/{id}")
    public ResponseEntity<ApiResponse<CashbackOfferResponse>> updateOffer(
        @PathVariable("id") Long id,
        @Valid @RequestBody CashbackOfferRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Cashback offer updated", cashbackService.updateOffer(id, request)));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<CashbackTransactionResponse>>> getAllTransactions() {
        return ResponseEntity.ok(ApiResponse.ok("All cashback transactions", cashbackService.getAllTransactions()));
    }

    @PostMapping("/transactions/webhook")
    public ResponseEntity<ApiResponse<CashbackTransactionResponse>> recordTransaction(
        @Valid @RequestBody CashbackTransactionWebhookRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Cashback transaction recorded", cashbackService.recordTransaction(request)));
    }

    @PutMapping("/transactions/{id}/confirm")
    public ResponseEntity<ApiResponse<CashbackTransactionResponse>> confirmTransaction(
        @PathVariable("id") Long id,
        @RequestBody(required = false) CashbackActionRequest request
    ) {
        String remarks = request != null ? request.getRemarks() : null;
        return ResponseEntity.ok(ApiResponse.ok("Cashback transaction confirmed", cashbackService.confirmTransaction(id, remarks)));
    }

    @PutMapping("/transactions/{id}/reject")
    public ResponseEntity<ApiResponse<CashbackTransactionResponse>> rejectTransaction(
        @PathVariable("id") Long id,
        @RequestBody(required = false) CashbackActionRequest request
    ) {
        String remarks = request != null ? request.getRemarks() : null;
        return ResponseEntity.ok(ApiResponse.ok("Cashback transaction rejected", cashbackService.rejectTransaction(id, remarks)));
    }
}
