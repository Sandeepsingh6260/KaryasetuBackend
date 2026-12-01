package co.karyasetu.service.impl;

import co.karyasetu.dto.request.CashbackClickRequest;
import co.karyasetu.dto.request.CashbackOfferRequest;
import co.karyasetu.dto.request.CashbackTransactionWebhookRequest;
import co.karyasetu.dto.request.PartnerBrandRequest;
import co.karyasetu.dto.response.CashbackOfferResponse;
import co.karyasetu.dto.response.CashbackTransactionResponse;
import co.karyasetu.dto.response.PartnerBrandResponse;
import co.karyasetu.exception.BadRequestException;
import co.karyasetu.exception.NotFoundException;
import co.karyasetu.model.CashbackOffer;
import co.karyasetu.model.CashbackTransaction;
import co.karyasetu.model.ClickTracking;
import co.karyasetu.model.Notification;
import co.karyasetu.model.PartnerBrand;
import co.karyasetu.model.PayoutTransaction;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.Wallet;
import co.karyasetu.model.enums.CashbackStatus;
import co.karyasetu.repository.CashbackOfferRepository;
import co.karyasetu.repository.CashbackTransactionRepository;
import co.karyasetu.repository.ClickTrackingRepository;
import co.karyasetu.repository.NotificationRepository;
import co.karyasetu.repository.PartnerBrandRepository;
import co.karyasetu.repository.PayoutTransactionRepository;
import co.karyasetu.repository.UserRepository;
import co.karyasetu.repository.WalletRepository;
import co.karyasetu.service.CashbackService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CashbackServiceImpl implements CashbackService {

    private final PartnerBrandRepository brandRepository;
    private final CashbackOfferRepository offerRepository;
    private final ClickTrackingRepository clickTrackingRepository;
    private final CashbackTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PayoutTransactionRepository payoutRepository;
    private final NotificationRepository notificationRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PartnerBrandResponse> getBrands(String categorySlug) {
        List<PartnerBrand> brands = (categorySlug == null || categorySlug.isBlank() || "all".equalsIgnoreCase(categorySlug))
            ? brandRepository.findByActiveTrueOrderByFeaturedDescNameAsc()
            : brandRepository.findByCategorySlugIgnoreCaseAndActiveTrueOrderByFeaturedDescNameAsc(categorySlug.trim());
        return brands.stream().map(this::toBrandResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PartnerBrandResponse getBrandBySlug(String slug) {
        PartnerBrand brand = brandRepository.findBySlug(slug)
            .orElseThrow(() -> new NotFoundException("Partner brand not found: " + slug));
        return toBrandResponse(brand);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CashbackOfferResponse> getOffersForBrand(Long brandId) {
        return offerRepository.findByBrandIdAndActiveTrueOrderByExpiryDateAsc(brandId)
            .stream()
            .map(this::toOfferResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CashbackOfferResponse> getOffersByBrandSlug(String slug) {
        PartnerBrand brand = brandRepository.findBySlug(slug)
            .orElseThrow(() -> new NotFoundException("Partner brand not found: " + slug));
        return getOffersForBrand(brand.getId());
    }

    @Override
    @Transactional
    public Map<String, String> trackClickAndGetRedirectUrl(
        Long userId,
        CashbackClickRequest request,
        String ipAddress,
        String userAgent
    ) {
        UserAccount user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));
        PartnerBrand brand = brandRepository.findById(request.getBrandId())
            .orElseThrow(() -> new NotFoundException("Partner brand not found"));

        CashbackOffer offer = null;
        if (request.getOfferId() != null) {
            offer = offerRepository.findById(request.getOfferId())
                .orElseThrow(() -> new NotFoundException("Cashback offer not found"));
        }

        String clickUuid = UUID.randomUUID().toString();
        clickTrackingRepository.save(ClickTracking.builder()
            .clickUuid(clickUuid)
            .user(user)
            .brand(brand)
            .offer(offer)
            .ipAddress(ipAddress)
            .userAgent(userAgent != null && userAgent.length() > 500 ? userAgent.substring(0, 500) : userAgent)
            .clickedAt(LocalDateTime.now())
            .build());

        String baseUrl = (offer != null && offer.getOfferUrl() != null && !offer.getOfferUrl().isBlank())
            ? offer.getOfferUrl()
            : brand.getAffiliateBaseUrl();
        String separator = baseUrl.contains("?") ? "&" : "?";
        String redirectUrl = baseUrl + separator + "ref=" + clickUuid;

        log.info("Tracked cashback click {} for user {} on brand {}", clickUuid, user.getEmail(), brand.getSlug());
        return Map.of("redirectUrl", redirectUrl, "clickUuid", clickUuid);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CashbackTransactionResponse> getUserCashbackHistory(Long userId) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(this::toTransactionResponse)
            .toList();
    }

    @Override
    @Transactional
    public CashbackTransactionResponse recordTransaction(CashbackTransactionWebhookRequest request) {
        if (transactionRepository.existsByClickUuidAndMerchantOrderId(request.getClickUuid(), request.getMerchantOrderId())) {
            throw new BadRequestException("Transaction already recorded for this click and order ID");
        }

        ClickTracking click = clickTrackingRepository.findByClickUuid(request.getClickUuid())
            .orElseThrow(() -> new NotFoundException("Click tracking record not found: " + request.getClickUuid()));

        PartnerBrand brand = click.getBrand();
        UserAccount user = click.getUser();

        BigDecimal userCashback = request.getTotalCommission()
            .multiply(BigDecimal.valueOf(brand.getUserSharePercent()))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        CashbackTransaction tx = transactionRepository.save(CashbackTransaction.builder()
            .clickUuid(click.getClickUuid())
            .user(user)
            .brand(brand)
            .merchantOrderId(request.getMerchantOrderId())
            .orderAmount(request.getOrderAmount())
            .totalCommission(request.getTotalCommission())
            .userCashbackAmount(userCashback)
            .status(CashbackStatus.PENDING)
            .expectedConfirmDate(LocalDate.now().plusDays(brand.getConfirmationDays()))
            .remarks("Tracked via affiliate network")
            .build());

        Wallet wallet = getOrCreateWallet(user);
        wallet.setPendingBalance(wallet.getPendingBalance() + userCashback.intValue());
        walletRepository.save(wallet);

        notificationRepository.save(Notification.builder()
            .user(user)
            .title("Cashback Tracked: ₹" + userCashback.intValue())
            .message("Your purchase on " + brand.getName() + " has tracked ₹" + userCashback + " pending cashback.")
            .type("CASHBACK")
            .linkUrl("/bookings")
            .build());

        return toTransactionResponse(tx);
    }

    @Override
    @Transactional
    public CashbackTransactionResponse confirmTransaction(Long txId, String remarks) {
        CashbackTransaction tx = transactionRepository.findById(txId)
            .orElseThrow(() -> new NotFoundException("Cashback transaction not found"));

        if (tx.getStatus() != CashbackStatus.PENDING) {
            throw new BadRequestException("Only pending transactions can be confirmed");
        }

        tx.setStatus(CashbackStatus.CONFIRMED);
        if (remarks != null && !remarks.isBlank()) {
            tx.setRemarks(remarks);
        }
        CashbackTransaction saved = transactionRepository.save(tx);

        int amount = tx.getUserCashbackAmount().intValue();
        Wallet wallet = getOrCreateWallet(tx.getUser());
        wallet.setPendingBalance(Math.max(0, wallet.getPendingBalance() - amount));
        wallet.setBalance(wallet.getBalance() + amount);
        wallet.setTotalEarned(wallet.getTotalEarned() + amount);
        walletRepository.save(wallet);

        notificationRepository.save(Notification.builder()
            .user(tx.getUser())
            .title("Cashback Confirmed! ₹" + amount)
            .message("Your cashback of ₹" + tx.getUserCashbackAmount() + " from " + tx.getBrand().getName() + " is now confirmed.")
            .type("CASHBACK")
            .linkUrl("/bookings")
            .build());

        return toTransactionResponse(saved);
    }

    @Override
    @Transactional
    public CashbackTransactionResponse rejectTransaction(Long txId, String remarks) {
        CashbackTransaction tx = transactionRepository.findById(txId)
            .orElseThrow(() -> new NotFoundException("Cashback transaction not found"));

        if (tx.getStatus() != CashbackStatus.PENDING) {
            throw new BadRequestException("Only pending transactions can be rejected");
        }

        tx.setStatus(CashbackStatus.REJECTED);
        tx.setRemarks(remarks != null && !remarks.isBlank() ? remarks : "Order cancelled or returned");
        CashbackTransaction saved = transactionRepository.save(tx);

        int amount = tx.getUserCashbackAmount().intValue();
        Wallet wallet = getOrCreateWallet(tx.getUser());
        wallet.setPendingBalance(Math.max(0, wallet.getPendingBalance() - amount));
        walletRepository.save(wallet);

        return toTransactionResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CashbackTransactionResponse> getAllTransactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(this::toTransactionResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartnerBrandResponse> getAllBrands() {
        return brandRepository.findAllByOrderByFeaturedDescNameAsc()
            .stream()
            .map(this::toBrandResponse)
            .toList();
    }

    @Override
    @Transactional
    public PartnerBrandResponse createBrand(PartnerBrandRequest request) {
        String slug = (request.getSlug() != null && !request.getSlug().isBlank())
            ? request.getSlug().trim().toLowerCase(Locale.ROOT)
            : request.getName().trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");

        PartnerBrand brand = PartnerBrand.builder()
            .name(request.getName().trim())
            .slug(slug)
            .logoUrl(request.getLogoUrl())
            .categorySlug(request.getCategorySlug().trim().toLowerCase(Locale.ROOT))
            .description(request.getDescription())
            .affiliateBaseUrl(request.getAffiliateBaseUrl().trim())
            .cashbackType(request.getCashbackType())
            .cashbackValue(request.getCashbackValue())
            .userSharePercent(request.getUserSharePercent() != null ? request.getUserSharePercent() : 60)
            .trackingSpeed(request.getTrackingSpeed() != null ? request.getTrackingSpeed() : "Tracks in 24 hrs")
            .confirmationDays(request.getConfirmationDays() != null ? request.getConfirmationDays() : 30)
            .active(request.getActive() != null ? request.getActive() : true)
            .featured(request.getFeatured() != null ? request.getFeatured() : false)
            .build();
        return toBrandResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional
    public PartnerBrandResponse updateBrand(Long id, PartnerBrandRequest request) {
        PartnerBrand brand = brandRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Partner brand not found"));
        brand.setName(request.getName().trim());
        if (request.getSlug() != null && !request.getSlug().isBlank()) {
            brand.setSlug(request.getSlug().trim().toLowerCase(Locale.ROOT));
        }
        brand.setLogoUrl(request.getLogoUrl());
        brand.setCategorySlug(request.getCategorySlug().trim().toLowerCase(Locale.ROOT));
        brand.setDescription(request.getDescription());
        brand.setAffiliateBaseUrl(request.getAffiliateBaseUrl().trim());
        brand.setCashbackType(request.getCashbackType());
        brand.setCashbackValue(request.getCashbackValue());
        if (request.getUserSharePercent() != null) brand.setUserSharePercent(request.getUserSharePercent());
        if (request.getTrackingSpeed() != null) brand.setTrackingSpeed(request.getTrackingSpeed());
        if (request.getConfirmationDays() != null) brand.setConfirmationDays(request.getConfirmationDays());
        if (request.getActive() != null) brand.setActive(request.getActive());
        if (request.getFeatured() != null) brand.setFeatured(request.getFeatured());
        return toBrandResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CashbackOfferResponse> getAllOffers() {
        return offerRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(this::toOfferResponse)
            .toList();
    }

    @Override
    @Transactional
    public CashbackOfferResponse createOffer(CashbackOfferRequest request) {
        PartnerBrand brand = brandRepository.findById(request.getBrandId())
            .orElseThrow(() -> new NotFoundException("Partner brand not found"));
        CashbackOffer offer = CashbackOffer.builder()
            .brand(brand)
            .title(request.getTitle().trim())
            .couponCode(request.getCouponCode())
            .offerUrl(request.getOfferUrl())
            .termsAndConditions(request.getTermsAndConditions())
            .expiryDate(request.getExpiryDate())
            .active(request.getActive() != null ? request.getActive() : true)
            .build();
        return toOfferResponse(offerRepository.save(offer));
    }

    @Override
    @Transactional
    public CashbackOfferResponse updateOffer(Long id, CashbackOfferRequest request) {
        CashbackOffer offer = offerRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Cashback offer not found"));
        if (request.getBrandId() != null) {
            PartnerBrand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new NotFoundException("Partner brand not found"));
            offer.setBrand(brand);
        }
        offer.setTitle(request.getTitle().trim());
        offer.setCouponCode(request.getCouponCode());
        offer.setOfferUrl(request.getOfferUrl());
        offer.setTermsAndConditions(request.getTermsAndConditions());
        offer.setExpiryDate(request.getExpiryDate());
        if (request.getActive() != null) offer.setActive(request.getActive());
        return toOfferResponse(offerRepository.save(offer));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getWalletSummary(Long userId) {
        UserAccount user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));
        Wallet wallet = walletRepository.findByLabourId(userId)
            .orElseGet(() -> Wallet.builder().labour(user).build());
        List<Map<String, Object>> payouts = payoutRepository.findByLabourIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(this::toPayoutMap)
            .toList();
        return Map.of(
            "balance", wallet.getBalance(),
            "pendingBalance", wallet.getPendingBalance(),
            "totalEarned", wallet.getTotalEarned(),
            "totalWithdrawn", wallet.getTotalWithdrawn(),
            "upiId", wallet.getUpiId() != null ? wallet.getUpiId() : "",
            "payouts", payouts
        );
    }

    @Override
    @Transactional
    public Map<String, Object> requestCashbackWithdrawal(Long userId, int amount, String upiId) {
        if (amount <= 0) {
            throw new BadRequestException("Withdrawal amount must be greater than zero");
        }
        UserAccount user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));
        Wallet wallet = getOrCreateWallet(user);
        if (amount > wallet.getBalance()) {
            throw new BadRequestException("Insufficient confirmed cashback balance");
        }
        String resolvedUpi = (upiId != null && !upiId.isBlank()) ? upiId.trim() : wallet.getUpiId();
        if (resolvedUpi == null || resolvedUpi.isBlank()) {
            throw new BadRequestException("UPI ID is required for withdrawal");
        }

        wallet.setBalance(wallet.getBalance() - amount);
        wallet.setTotalWithdrawn(wallet.getTotalWithdrawn() + amount);
        wallet.setUpiId(resolvedUpi);
        walletRepository.save(wallet);

        PayoutTransaction payout = payoutRepository.save(PayoutTransaction.builder()
            .wallet(wallet)
            .labour(user)
            .amount(amount)
            .fee(0)
            .status("PENDING")
            .upiId(resolvedUpi)
            .build());

        notificationRepository.save(Notification.builder()
            .user(user)
            .title("UPI Withdrawal Requested: ₹" + amount)
            .message("Your cashback withdrawal of ₹" + amount + " to " + resolvedUpi + " is pending admin approval.")
            .type("PAYOUT")
            .linkUrl("/bookings")
            .build());

        return toPayoutMap(payout);
    }

    private Map<String, Object> toPayoutMap(PayoutTransaction tx) {
        return Map.of(
            "id", tx.getId(),
            "amount", tx.getAmount(),
            "status", tx.getStatus(),
            "upiId", tx.getUpiId() != null ? tx.getUpiId() : "",
            "utrNumber", tx.getUtrNumber() != null ? tx.getUtrNumber() : "",
            "createdAt", tx.getCreatedAt() != null ? tx.getCreatedAt().toString() : ""
        );
    }

    private Wallet getOrCreateWallet(UserAccount user) {
        return walletRepository.findByLabourId(user.getId())
            .orElseGet(() -> walletRepository.save(Wallet.builder().labour(user).build()));
    }

    private PartnerBrandResponse toBrandResponse(PartnerBrand brand) {
        return PartnerBrandResponse.builder()
            .id(brand.getId())
            .name(brand.getName())
            .slug(brand.getSlug())
            .logoUrl(brand.getLogoUrl())
            .categorySlug(brand.getCategorySlug())
            .description(brand.getDescription())
            .affiliateBaseUrl(brand.getAffiliateBaseUrl())
            .cashbackType(brand.getCashbackType())
            .cashbackValue(brand.getCashbackValue())
            .userSharePercent(brand.getUserSharePercent())
            .trackingSpeed(brand.getTrackingSpeed())
            .confirmationDays(brand.getConfirmationDays())
            .active(brand.isActive())
            .featured(brand.isFeatured())
            .build();
    }

    private CashbackOfferResponse toOfferResponse(CashbackOffer offer) {
        return CashbackOfferResponse.builder()
            .id(offer.getId())
            .brandId(offer.getBrand().getId())
            .brandName(offer.getBrand().getName())
            .title(offer.getTitle())
            .couponCode(offer.getCouponCode())
            .offerUrl(offer.getOfferUrl())
            .termsAndConditions(offer.getTermsAndConditions())
            .expiryDate(offer.getExpiryDate())
            .active(offer.isActive())
            .build();
    }

    private CashbackTransactionResponse toTransactionResponse(CashbackTransaction tx) {
        return CashbackTransactionResponse.builder()
            .id(tx.getId())
            .clickUuid(tx.getClickUuid())
            .userId(tx.getUser().getId())
            .userEmail(tx.getUser().getEmail())
            .brandName(tx.getBrand().getName())
            .brandLogoUrl(tx.getBrand().getLogoUrl())
            .merchantOrderId(tx.getMerchantOrderId())
            .orderAmount(tx.getOrderAmount())
            .totalCommission(tx.getTotalCommission())
            .userCashbackAmount(tx.getUserCashbackAmount())
            .status(tx.getStatus())
            .expectedConfirmDate(tx.getExpectedConfirmDate())
            .remarks(tx.getRemarks())
            .createdAt(tx.getCreatedAt())
            .build();
    }
}
