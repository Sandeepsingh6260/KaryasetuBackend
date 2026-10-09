package co.karyasetu.service;

import co.karyasetu.dto.request.KycVerificationRequest;
import co.karyasetu.dto.response.AdminDashboardResponse;
import co.karyasetu.dto.response.AuditLogResponse;
import co.karyasetu.dto.response.KycDocDetailResponse;
import java.util.List;

public interface AdminKycService {

    List<KycDocDetailResponse> getPendingKycDocs();

    List<KycDocDetailResponse> getAllKycDocs();

    KycDocDetailResponse verifyKycDoc(Long docId, KycVerificationRequest request, String adminEmail);

    AdminDashboardResponse getDashboardAnalytics();

    List<AuditLogResponse> getAuditLogs();
}
