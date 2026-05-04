package com.finder.admin.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.finder.admin.dto.AdminUserView;
import com.finder.admin.user.AccountStatus;
import com.finder.admin.user.UserRow;
import com.finder.admin.user.UserRowRepository;
import com.finder.common.exception.DomainException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

    private final UserRowRepository userRowRepository;

    public AdminUserService(UserRowRepository userRowRepository) {
        this.userRowRepository = userRowRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminUserView> list(int size) {
        if (size > 200) {
            size = 200;
        }
        return userRowRepository
                .findByOrderByCreatedAtDesc(PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(this::toView)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AdminUserView getById(UUID id) {
        var u = userRowRepository
                .findById(id)
                .orElseThrow(() -> new DomainException("NOT_FOUND", "Пользователь не найден"));
        return toView(u);
    }

    @Transactional
    public void setBlocked(UUID id, boolean block) {
        var u = userRowRepository
                .findById(id)
                .orElseThrow(() -> new DomainException("NOT_FOUND", "Пользователь не найден"));
        u.setStatus(block ? AccountStatus.BLOCKED : AccountStatus.ACTIVE);
        u.setUpdatedAt(Instant.now());
    }

    private AdminUserView toView(UserRow u) {
        return new AdminUserView(
                u.getId(),
                u.getEmail(),
                u.getFirstName(),
                u.getLastName(),
                u.getAge(),
                u.getGender(),
                u.getRole(),
                u.getStatus(),
                u.isEmailVerified(),
                u.getCreatedAt(),
                u.getUpdatedAt()
        );
    }
}
