package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Notification;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void createNotification(User user, String message) {
        notificationRepository.save(new Notification(user, message));
    }

    public List<Notification> getNotificationsForUser(Long userId) {
        return notificationRepository.findByUser_UserIdOrderByCreatedAtDesc(userId);
    }

    public int countUnreadForUser(Long userId) {
        return notificationRepository.countByUser_UserIdAndReadFalse(userId);
    }

    @Transactional
    public void markAllReadForUser(Long userId) {
        notificationRepository.markAllReadByUserId(userId);
    }
}
