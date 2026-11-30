package co.karyasetu.service.impl;

import co.karyasetu.dto.response.NotificationResponse;
import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.mapper.NotificationMapper;
import co.karyasetu.model.Notification;
import co.karyasetu.model.UserAccount;
import co.karyasetu.repository.NotificationRepository;
import co.karyasetu.service.NotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(UserAccount user) {
        if (user == null) throw new UnauthorizedException("Login zaroori hai");
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
            .map(notificationMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(UserAccount user) {
        if (user == null) return 0;
        return notificationRepository.countByUserIdAndReadFalse(user.getId());
    }

    @Override
    @Transactional
    public boolean markAsRead(UserAccount user, Long notificationId) {
        if (user == null) throw new UnauthorizedException("Login zaroori hai");
        notificationRepository.findById(notificationId).ifPresent(n -> {
            if (n.getUser().getId().equals(user.getId())) {
                n.setRead(true);
                notificationRepository.save(n);
            }
        });
        return true;
    }

    @Override
    @Transactional
    public boolean markAllAsRead(UserAccount user) {
        if (user == null) throw new UnauthorizedException("Login zaroori hai");
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(user.getId());
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        return true;
    }
}
