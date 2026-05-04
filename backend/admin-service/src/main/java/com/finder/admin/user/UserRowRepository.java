package com.finder.admin.user;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRowRepository extends JpaRepository<UserRow, UUID> {

    Page<UserRow> findByOrderByCreatedAtDesc(Pageable page);
}
