package com.finder.notify.service;

import java.util.UUID;

import com.finder.notify.domain.NotificationEntity;
import com.finder.notify.repo.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationPersistenceService {

    private static final Logger log = LoggerFactory.getLogger(NotificationPersistenceService.class);

    private final NotificationRepository notificationRepository;

    public NotificationPersistenceService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void create(UUID userId, String type, String title, String body) {
        var e = new NotificationEntity();
        e.setUserId(userId);
        e.setType(type);
        e.setTitle(title);
        e.setBody(body);
        e.setRead(false);
        notificationRepository.save(e);
        log.info(
                "Notification persisted: id={} userId={} type={} title={} (MVP: push/email не отправлялись)",
                e.getId(),
                userId,
                type,
                title
        );
    }
}
