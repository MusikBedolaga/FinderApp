package com.finder.notify.service;

import java.util.List;
import java.util.UUID;
import com.finder.common.exception.DomainException;
import com.finder.notify.domain.NotificationEntity;
import com.finder.notify.dto.NotificationView;
import com.finder.notify.repo.NotificationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationQueryService {

    private final NotificationRepository repository;

    public NotificationQueryService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<NotificationView> my(UUID user, int size) {
        if (size > 200) {
            size = 200;
        }
        var p = repository.findByUserIdOrderByCreatedAtDesc(
                user, PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return p.getContent().stream().map(this::toView).toList();
    }

    @Transactional
    public void markRead(UUID user, UUID id) {
        NotificationEntity n = repository
                .findById(id)
                .orElseThrow(() -> new DomainException("NOT_FOUND", "Нет уведомления"));
        if (!n.getUserId().equals(user)) {
            throw new DomainException("FORBIDDEN", "Нет доступа");
        }
        n.setRead(true);
        repository.save(n);
    }

    @Transactional
    public void markAllRead(UUID user) {
        repository.markAllReadForUser(user);
    }

    private NotificationView toView(NotificationEntity e) {
        var v = new NotificationView();
        v.setId(e.getId());
        v.setType(e.getType());
        v.setTitle(e.getTitle());
        v.setBody(e.getBody());
        v.setRead(e.isRead());
        v.setCreatedAt(e.getCreatedAt());
        return v;
    }
}
