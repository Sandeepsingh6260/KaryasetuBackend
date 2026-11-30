package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.response.NotificationResponse;
import co.karyasetu.model.UserAccount;
import co.karyasetu.security.SecurityUtils;
import co.karyasetu.service.NotificationService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getMyNotifications() {
        UserAccount user = securityUtils.getCurrentUser();
        List<NotificationResponse> list = notificationService.getMyNotifications(user);
        return ResponseEntity.ok(ApiResponse.ok("Notifications", list));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount() {
        UserAccount user = securityUtils.getCurrentUser();
        long count = notificationService.getUnreadCount(user);
        return ResponseEntity.ok(ApiResponse.ok("Unread count", Map.of("unreadCount", count)));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Boolean>> markAsRead(@PathVariable("id") Long id) {
        UserAccount user = securityUtils.getCurrentUser();
        boolean res = notificationService.markAsRead(user, id);
        return ResponseEntity.ok(ApiResponse.ok("Notification marked read", res));
    }

    @PostMapping("/read-all")
    public ResponseEntity<ApiResponse<Boolean>> markAllRead() {
        UserAccount user = securityUtils.getCurrentUser();
        boolean res = notificationService.markAllAsRead(user);
        return ResponseEntity.ok(ApiResponse.ok("All notifications marked read", res));
    }
}
