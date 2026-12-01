package co.karyasetu.service;

import co.karyasetu.dto.request.CashbackClickRequest;
import co.karyasetu.dto.request.CashbackOfferRequest;
import co.karyasetu.dto.request.CashbackTransactionWebhookRequest;
import co.karyasetu.dto.request.PartnerBrandRequest;
import co.karyasetu.dto.response.CashbackOfferResponse;
import co.karyasetu.dto.response.CashbackTransactionResponse;
import co.karyasetu.dto.response.PartnerBrandResponse;
import java.util.List;
import java.util.Map;

/**
 * Service interface for partner cashback brands, offers, click tracking, and transaction lifecycle.
 */
public interface CashbackService {

    List<PartnerBrandResponse> getBrands(String categorySlug);

    PartnerBrandResponse getBrandBySlug(String slug);

    List<CashbackOfferResponse> getOffersForBrand(Long brandId);

    List<CashbackOfferResponse> getOffersByBrandSlug(String slug);

    Map<String, String> trackClickAndGetRedirectUrl(
        Long userId,
        CashbackClickRequest request,
        String ipAddress,
        String userAgent
    );

    List<CashbackTransactionResponse> getUserCashbackHistory(Long userId);

    CashbackTransactionResponse recordTransaction(CashbackTransactionWebhookRequest request);

    CashbackTransactionResponse confirmTransaction(Long txId, String remarks);

    CashbackTransactionResponse rejectTransaction(Long txId, String remarks);

    List<CashbackTransactionResponse> getAllTransactions();

    List<PartnerBrandResponse> getAllBrands();

    PartnerBrandResponse createBrand(PartnerBrandRequest request);

    PartnerBrandResponse updateBrand(Long id, PartnerBrandRequest request);

    List<CashbackOfferResponse> getAllOffers();

    CashbackOfferResponse createOffer(CashbackOfferRequest request);

    CashbackOfferResponse updateOffer(Long id, CashbackOfferRequest request);

    Map<String, Object> getWalletSummary(Long userId);

    Map<String, Object> requestCashbackWithdrawal(Long userId, int amount, String upiId);
}
