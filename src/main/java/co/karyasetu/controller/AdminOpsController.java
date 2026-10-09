package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.model.*;
import co.karyasetu.model.enums.UserRole;
import co.karyasetu.repository.*;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOpsController {

    private final UserRepository userRepository;
    private final LabourProfileRepository profileRepository;
    private final BookingRepository bookingRepository;
    private final KycDocRepository kycDocRepository;
    private final DisputeRepository disputeRepository;
    private final PayoutTransactionRepository payoutRepository;
    private final WalletRepository walletRepository;
    private final PlatformConfigRepository configRepository;
    private final NotificationRepository notificationRepository;

    // --- Worker 360 Management ---
    @GetMapping("/workers")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllWorkers() {
        List<LabourProfile> profiles = profileRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (LabourProfile p : profiles) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", p.getId());
            map.put("userId", p.getUser().getId());
            map.put("email", p.getUser().getEmail());
            map.put("name", p.getName());
            map.put("phone", p.getPhone());
            map.put("categoryId", p.getCategoryId());
            map.put("city", p.getCity());
            map.put("area", p.getArea());
            map.put("experienceYears", p.getExperienceYears());
            map.put("verified", p.isVerified());
            map.put("verifiedScore", p.getVerifiedScore());
            map.put("banned", p.isBanned());
            map.put("banReason", p.getBanReason());
            map.put("rating", p.getRating());
            map.put("jobsDone", p.getJobsDone());
            map.put("online", p.isOnline());
            map.put("dailyRate", p.getDailyRate());
            map.put("visitCharge", p.getVisitCharge());
            result.add(map);
        }
        return ResponseEntity.ok(ApiResponse.ok("Workers retrieved", result));
    }

    @PatchMapping("/workers/{id}/status")
    public ResponseEntity<ApiResponse<LabourProfile>> updateWorkerStatus(
            @PathVariable Long id, @RequestBody Map<String, Object> req) {
        LabourProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Worker not found"));
        if (req.containsKey("verified")) {
            profile.setVerified(Boolean.TRUE.equals(req.get("verified")));
        }
        if (req.containsKey("banned")) {
            profile.setBanned(Boolean.TRUE.equals(req.get("banned")));
            if (profile.isBanned() && req.containsKey("banReason")) {
                profile.setBanReason((String) req.get("banReason"));
            } else if (!profile.isBanned()) {
                profile.setBanReason(null);
            }
        }
        if (req.containsKey("verifiedScore")) {
            profile.setVerifiedScore(((Number) req.get("verifiedScore")).intValue());
        }
        LabourProfile saved = profileRepository.save(profile);
        return ResponseEntity.ok(ApiResponse.ok("Worker status updated", saved));
    }

    // --- Customer 360 Management ---
    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllCustomers() {
        List<UserAccount> customers = userRepository.findAll().stream()
                .filter(u -> u.getRole() == UserRole.CUSTOMER)
                .toList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserAccount c : customers) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("email", c.getEmail());
            map.put("fullName", c.getFullName());
            map.put("phone", c.getPhone());
            map.put("createdAt", c.getCreatedAt());
            map.put("totalBookings", bookingRepository.findByCustomerIdOrderByCreatedAtDesc(c.getId()).size());
            result.add(map);
        }
        return ResponseEntity.ok(ApiResponse.ok("Customers retrieved", result));
    }

    // --- Payout Operations ---
    @GetMapping("/payouts")
    public ResponseEntity<ApiResponse<List<PayoutTransaction>>> getAllPayouts() {
        List<PayoutTransaction> list = payoutRepository.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(ApiResponse.ok("Payouts list", list));
    }

    @PostMapping("/payouts/{id}/approve")
    public ResponseEntity<ApiResponse<PayoutTransaction>> approvePayout(
            @PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        PayoutTransaction tx = payoutRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payout transaction not found"));
        tx.setStatus("PAID");
        tx.setPaidAt(LocalDateTime.now());
        String utr = (body != null && body.containsKey("utr"))
                ? body.get("utr")
                : "UTR-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
        tx.setUtrNumber(utr);
        PayoutTransaction saved = payoutRepository.save(tx);
        return ResponseEntity.ok(ApiResponse.ok("Payout approved and settled", saved));
    }

    // --- Disputes Desk ---
    @GetMapping("/disputes")
    public ResponseEntity<ApiResponse<List<Dispute>>> getAllDisputes() {
        List<Dispute> list = disputeRepository.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(ApiResponse.ok("Disputes list", list));
    }

    @PostMapping("/disputes/{id}/resolve")
    public ResponseEntity<ApiResponse<Dispute>> resolveDispute(
            @PathVariable Long id, @RequestBody Map<String, String> req) {
        Dispute d = disputeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dispute not found"));
        d.setStatus(req.getOrDefault("status", "RESOLVED"));
        d.setResolutionRemarks(req.getOrDefault("remarks", "Resolved by Super Admin"));
        Dispute saved = disputeRepository.save(d);
        return ResponseEntity.ok(ApiResponse.ok("Dispute resolved", saved));
    }

    // --- Broadcast Notifications ---
    @PostMapping("/notifications/broadcast")
    public ResponseEntity<ApiResponse<Map<String, Object>>> broadcast(
            @RequestBody Map<String, String> req) {
        String title = req.get("title");
        String message = req.get("message");
        String targetRole = req.getOrDefault("targetRole", "ALL"); // ALL, CUSTOMER, LABOUR

        List<UserAccount> users = userRepository.findAll();
        int sentCount = 0;
        for (UserAccount u : users) {
            if ("ALL".equalsIgnoreCase(targetRole)
                    || targetRole.equalsIgnoreCase(u.getRole().name())) {
                notificationRepository.save(Notification.builder()
                        .user(u)
                        .title(title)
                        .message(message)
                        .type("ANNOUNCEMENT")
                        .linkUrl("/notifications")
                        .read(false)
                        .build());
                sentCount++;
            }
        }
        Map<String, Object> res = new HashMap<>();
        res.put("sentCount", sentCount);
        return ResponseEntity.ok(ApiResponse.ok("Broadcast notification sent", res));
    }

    // --- Platform Config ---
    @GetMapping("/config")
    public ResponseEntity<ApiResponse<List<PlatformConfig>>> getConfig() {
        return ResponseEntity.ok(ApiResponse.ok("Platform config", configRepository.findAll()));
    }

    @PutMapping("/config")
    public ResponseEntity<ApiResponse<PlatformConfig>> updateConfig(
            @RequestBody PlatformConfig config) {
        Optional<PlatformConfig> existing = configRepository.findByConfigKey(config.getConfigKey());
        PlatformConfig entity = existing.orElse(config);
        entity.setConfigValue(config.getConfigValue());
        if (config.getDescription() != null) entity.setDescription(config.getDescription());
        PlatformConfig saved = configRepository.save(entity);
        return ResponseEntity.ok(ApiResponse.ok("Platform config updated", saved));
    }

    // --- CSV Data Export ---
    @GetMapping(value = "/exports/{type}", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> exportCsv(@PathVariable String type) {
        StringBuilder sb = new StringBuilder();
        if ("bookings".equalsIgnoreCase(type)) {
            sb.append("BookingNumber,Customer,Worker,Category,ServiceType,Date,Slot,TotalAmount,Paid,Status\n");
            for (Booking b : bookingRepository.findAll()) {
                sb.append(b.getBookingNumber()).append(",")
                  .append(b.getCustomerName()).append(",")
                  .append(b.getLabour() != null ? b.getLabour().getFullName() : "N/A").append(",")
                  .append(b.getCategoryId()).append(",")
                  .append(b.getServiceType()).append(",")
                  .append(b.getScheduledDate()).append(",")
                  .append("\"").append(b.getTimeSlot()).append("\",")
                  .append(b.getTotalAmount()).append(",")
                  .append(b.isPaid()).append(",")
                  .append(b.getStatus()).append("\n");
            }
        } else if ("workers".equalsIgnoreCase(type)) {
            sb.append("ID,Name,Phone,Category,City,Experience,Rating,JobsDone,Verified,Banned\n");
            for (LabourProfile p : profileRepository.findAll()) {
                sb.append(p.getId()).append(",")
                  .append("\"").append(p.getName()).append("\",")
                  .append(p.getPhone()).append(",")
                  .append(p.getCategoryId()).append(",")
                  .append(p.getCity()).append(",")
                  .append(p.getExperienceYears()).append(",")
                  .append(p.getRating()).append(",")
                  .append(p.getJobsDone()).append(",")
                  .append(p.isVerified()).append(",")
                  .append(p.isBanned()).append("\n");
            }
        } else if ("kyc".equalsIgnoreCase(type)) {
            sb.append("ID,User,DocType,Status,Remarks,CreatedAt\n");
            for (KycDoc k : kycDocRepository.findAll()) {
                sb.append(k.getId()).append(",")
                  .append(k.getUser().getEmail()).append(",")
                  .append(k.getDocType()).append(",")
                  .append(k.getStatus()).append(",")
                  .append("\"").append(k.getRemarks() != null ? k.getRemarks() : "").append("\",")
                  .append(k.getCreatedAt()).append("\n");
            }
        } else {
            sb.append("Type,Status\n").append(type).append(",Exported\n");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=karyasetu_" + type + ".csv")
                .body(sb.toString());
    }
}
