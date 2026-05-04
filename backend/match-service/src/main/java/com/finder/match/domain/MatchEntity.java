package com.finder.match.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "matches",
        uniqueConstraints = @UniqueConstraint(name = "matches_users_uk", columnNames = { "user_a", "user_b" })
)
public class MatchEntity {

    @Id
    private UUID id;

    @Column(name = "user_a", nullable = false, updatable = false)
    private UUID userA;

    @Column(name = "user_b", nullable = false, updatable = false)
    private UUID userB;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MatchStatus status = MatchStatus.ACTIVE;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (status == null) {
            status = MatchStatus.ACTIVE;
        }
    }

    public static UUID[] orderedPair(UUID u1, UUID u2) {
        if (u1.toString().compareTo(u2.toString()) < 0) {
            return new UUID[] { u1, u2 };
        }
        return new UUID[] { u2, u1 };
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserA() {
        return userA;
    }

    public void setUserA(UUID userA) {
        this.userA = userA;
    }

    public UUID getUserB() {
        return userB;
    }

    public void setUserB(UUID userB) {
        this.userB = userB;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
