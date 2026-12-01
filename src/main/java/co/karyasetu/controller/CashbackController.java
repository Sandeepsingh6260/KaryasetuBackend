package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.CashbackClickRequest;
import co.karyasetu.dto.response.CashbackOfferResponse;
import co.karyasetu.dto.response.CashbackTransactionResponse;
import co.karyasetu.dto.response.PartnerBrandResponse;
import co.karyasetu.model.UserAccount;
import co.karyasetu.security.SecurityUtils;
import co.karyasetu.service.CashbackService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cashback")
@RequiredArgsConstructor
public class CashbackController {

    private final CashbackService cashbackService;
    private final SecurityUtils securityUtils;

    @GetMapping("/brands")
    public ResponseEntity<ApiResponse<List<PartnerBrandResponse>>> getBrands(
        @RequestParam(value = "category", required = false) String category
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Partner brands loaded", cashbackService.getBrands(category)));
    }

    @GetMapping("/brands/{slug}")
    public ResponseEntity<ApiResponse<PartnerBrandResponse>> getBrandBySlug(@PathVariable("slug") String slug) {
        return ResponseEntity.ok(ApiResponse.ok("Partner brand details", cashbackService.getBrandBySlug(slug)));
    }

    @GetMapping("/brands/{slug}/offers")
    public ResponseEntity<ApiResponse<List<CashbackOfferResponse>>> getOffersByBrandSlug(
        @PathVariable("slug") String slug
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Brand offers loaded", cashbackService.getOffersByBrandSlug(slug)));
    }

    @PostMapping("/click")
    public ResponseEntity<ApiResponse<Map<String, String>>> trackClick(
        @Valid @RequestBody CashbackClickRequest request,
        HttpServletRequest httpRequest
    ) {
        UserAccount user = securityUtils.getCurrentUser();
        String ipAddress = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");
        Map<String, String> result = cashbackService.trackClickAndGetRedirectUrl(
            user.getId(),
            request,
            ipAddress,
            userAgent
        );
        return ResponseEntity.ok(ApiResponse.ok("Click tracked", result));
    }

    @GetMapping("/my-history")
    public ResponseEntity<ApiResponse<List<CashbackTransactionResponse>>> getMyCashbackHistory() {
        UserAccount user = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(
            "Cashback history loaded",
            cashbackService.getUserCashbackHistory(user.getId())
        ));
    }

    @GetMapping("/wallet")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCashbackWallet() {
        UserAccount user = securityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(
            "Cashback wallet loaded",
            cashbackService.getWalletSummary(user.getId())
        ));
    }

    @PostMapping("/wallet/withdraw")
    public ResponseEntity<ApiResponse<Map<String, Object>>> withdrawCashback(
        @RequestBody Map<String, Object> request
    ) {
        UserAccount user = securityUtils.getCurrentUser();
        int amount = request.get("amount") instanceof Number n ? n.intValue() : 0;
        String upiId = request.get("upiId") != null ? request.get("upiId").toString() : null;
        return ResponseEntity.ok(ApiResponse.ok(
            "Withdrawal request submitted",
            cashbackService.requestCashbackWithdrawal(user.getId(), amount, upiId)
        ));
    }
}
