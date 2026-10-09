package co.karyasetu.mapper;

import co.karyasetu.dto.response.NotificationResponse;
import co.karyasetu.model.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification notification) {
        if (notification == null) {
            return null;
        }
        return NotificationResponse.builder()
            .id(notification.getId())
            .title(notification.getTitle())
            .message(notification.getMessage())
            .type(notification.getType())
            .isRead(notification.isRead())
            .linkUrl(notification.getLinkUrl())
            .createdAt(notification.getCreatedAt())
            .build();
    }
}
