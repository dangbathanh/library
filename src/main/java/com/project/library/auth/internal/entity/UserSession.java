package com.project.library.auth.internal.entity;

import com.project.library.core.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_sessions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserSession extends BaseEntity {
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "refresh_token_hash", nullable = false)
    private String refreshTokenHash;
    @Column(name = "parent_id")
    private UUID parentId;
    @Column(nullable = false)
    private Instant expiresAt;
    @Column
    private Instant revokedAt;
}
