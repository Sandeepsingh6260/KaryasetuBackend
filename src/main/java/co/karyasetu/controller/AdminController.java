package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.response.AdminDashboardResponse;
import co.karyasetu.dto.response.AuditLogResponse;
import co.karyasetu.service.AdminKycService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminKycService adminKycService;

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getAnalytics() {
        AdminDashboardResponse res = adminKycService.getDashboardAnalytics();
        return ResponseEntity.ok(ApiResponse.ok("Platform analytics", res));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> getAuditLogs() {
        List<AuditLogResponse> list = adminKycService.getAuditLogs();
        return ResponseEntity.ok(ApiResponse.ok("System audit trail", list));
    }
}
