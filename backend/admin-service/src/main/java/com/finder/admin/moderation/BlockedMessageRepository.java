package com.finder.admin.moderation;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockedMessageRepository extends JpaRepository<BlockedMessageEntity, UUID> {

    List<BlockedMessageEntity> findByOrderByCreatedAtDesc();
}
