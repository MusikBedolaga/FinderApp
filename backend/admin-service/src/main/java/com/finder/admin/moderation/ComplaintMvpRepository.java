package com.finder.admin.moderation;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintMvpRepository extends JpaRepository<ComplaintMvpEntity, UUID> {

    List<ComplaintMvpEntity> findByOrderByCreatedAtDesc();
}
