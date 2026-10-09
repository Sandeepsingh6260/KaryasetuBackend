package co.karyasetu.service;

import co.karyasetu.dto.response.NotificationResponse;
import co.karyasetu.model.UserAccount;
import java.util.List;

public interface NotificationService {
    List<NotificationResponse> getMyNotifications(UserAccount user);
    long getUnreadCount(UserAccount user);
    boolean markAsRead(UserAccount user, Long notificationId);
    boolean markAllAsRead(UserAccount user);
}
