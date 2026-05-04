package com.finder.notify.repo;

import java.util.UUID;

import com.finder.notify.domain.NotificationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<NotificationEntity, UUID> {

    Page<NotificationEntity> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable page);

    @Modifying
    @Query("update NotificationEntity n set n.readFlag = true where n.userId = :uid and n.readFlag = false")
    int markAllReadForUser(@Param("uid") UUID userId);
}
