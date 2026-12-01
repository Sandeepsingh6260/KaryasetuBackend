package co.karyasetu.service.impl;

import co.karyasetu.dto.request.KycVerificationRequest;
import co.karyasetu.dto.response.AdminDashboardResponse;
import co.karyasetu.dto.response.AuditLogResponse;
import co.karyasetu.dto.response.KycDocDetailResponse;
import co.karyasetu.exception.NotFoundException;
import co.karyasetu.mapper.KycDocMapper;
import co.karyasetu.model.AuditLog;
import co.karyasetu.model.KycDoc;
import co.karyasetu.model.LabourProfile;
import co.karyasetu.model.Notification;
import co.karyasetu.model.enums.BookingStatus;
import co.karyasetu.model.enums.CashbackStatus;
import co.karyasetu.model.enums.KycDocStatus;
import co.karyasetu.model.enums.UserRole;
import co.karyasetu.repository.AuditLogRepository;
import co.karyasetu.repository.BookingRepository;
import co.karyasetu.repository.CashbackTransactionRepository;
import co.karyasetu.repository.KycDocRepository;
import co.karyasetu.repository.LabourProfileRepository;
import co.karyasetu.repository.NotificationRepository;
import co.karyasetu.repository.PaymentRepository;
import co.karyasetu.repository.UserRepository;
import co.karyasetu.service.AdminKycService;
import co.karyasetu.service.MailService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminKycServiceImpl implements AdminKycService {

    private final KycDocRepository kycDocRepository;
    private final LabourProfileRepository labourProfileRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;
    private final CashbackTransactionRepository cashbackTransactionRepository;
    private final KycDocMapper kycDocMapper;
    private final MailService mailService;

    @Override
    @Transactional(readOnly = true)
    public List<KycDocDetailResponse> getPendingKycDocs() {
        return kycDocRepository.findByStatusIn(List.of(KycDocStatus.PENDING, KycDocStatus.UPLOADED))
            .stream()
            .map(kycDocMapper::toKycDocDetailResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<KycDocDetailResponse> getAllKycDocs() {
        return kycDocRepository.findAll()
            .stream()
            .map(kycDocMapper::toKycDocDetailResponse)
            .toList();
    }

    @Override
    @Transactional
    public KycDocDetailResponse verifyKycDoc(Long docId, KycVerificationRequest request, String adminEmail) {
        KycDoc doc = kycDocRepository.findById(docId)
            .orElseThrow(() -> new NotFoundException("KycDoc nahi mila"));

        KycDocStatus status = request.getStatus();
        doc.setStatus(status);
        doc.setRemarks(request.getRemarks());

        KycDoc updated = kycDocRepository.save(doc);

        Long userId = doc.getUser().getId();

        // Check if labourer should now be verified
        if (status == KycDocStatus.VERIFIED) {
            LabourProfile profile = labourProfileRepository.findByUserId(userId).orElse(null);
            if (profile != null) {
                profile.setVerified(true);
                labourProfileRepository.save(profile);
            }
        }

        // Notify labourer
        notificationRepository.save(Notification.builder()
            .user(doc.getUser())
            .title("KYC Document " + (status == KycDocStatus.VERIFIED ? "Approved! ✓" : "Rejected"))
            .message("Aapka " + doc.getDocType() + " document admin dwara " + status + " kar diya gaya hai. " + (request.getRemarks() != null ? "Note: " + request.getRemarks() : ""))
            .type("KYC")
            .linkUrl("/labour")
            .build());

        // Audit Log
        auditLogRepository.save(AuditLog.builder()
            .actorEmail(adminEmail != null ? adminEmail : "admin@karyasetu.co")
            .action("KYC_" + status.name())
            .targetType("KYC_DOC")
            .targetId(String.valueOf(docId))
            .details("DocType: " + doc.getDocType() + " for user " + doc.getUser().getEmail() + ". Remarks: " + request.getRemarks())
            .logTime(LocalDateTime.now())
            .build());

        mailService.sendKycStatusEmail(doc.getUser().getEmail(), doc.getDocType().name(), status.name());
        log.info("KYC doc {} updated to status {} by admin", docId, status);

        return kycDocMapper.toKycDocDetailResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardAnalytics() {
        long totalUsers = userRepository.count();
        long totalCustomers = userRepository.findAll().stream().filter(u -> u.getRole() == UserRole.CUSTOMER).count();
        long totalLabours = userRepository.findAll().stream().filter(u -> u.getRole() == UserRole.LABOUR).count();
        long verifiedLabours = labourProfileRepository.findByVerifiedTrue().size();
        long pendingKyc = kycDocRepository.findByStatusIn(List.of(KycDocStatus.PENDING, KycDocStatus.UPLOADED)).size();
        long totalBookings = bookingRepository.count();
        long completedBookings = bookingRepository.countByStatus(BookingStatus.COMPLETED);
        long activeBookings = bookingRepository.countByStatus(BookingStatus.ACCEPTED) + bookingRepository.countByStatus(BookingStatus.IN_PROGRESS);
        long totalGmv = paymentRepository.calculateTotalGmv();
        long totalRevenue = paymentRepository.calculateTotalRevenue();
        long pendingCashbacks = cashbackTransactionRepository.countByStatus(CashbackStatus.PENDING);

        return AdminDashboardResponse.builder()
            .totalUsers(totalUsers)
            .totalCustomers(totalCustomers)
            .totalLabours(totalLabours)
            .verifiedLabours(verifiedLabours)
            .pendingKycDocs(pendingKyc)
            .totalBookings(totalBookings)
            .completedBookings(completedBookings)
            .activeBookings(activeBookings)
            .totalGmv(totalGmv)
            .totalPlatformRevenue(totalRevenue)
            .pendingCashbacks(pendingCashbacks)
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAuditLogs() {
        return auditLogRepository.findTop50ByOrderByLogTimeDesc().stream()
            .map(a -> AuditLogResponse.builder()
                .id(a.getId())
                .actorEmail(a.getActorEmail())
                .action(a.getAction())
                .targetType(a.getTargetType())
                .targetId(a.getTargetId())
                .details(a.getDetails())
                .ipAddress(a.getIpAddress())
                .logTime(a.getLogTime())
                .build())
            .toList();
    }
}
