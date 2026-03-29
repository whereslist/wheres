package com.wheres.api.community.infrastructure.persistence;

import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "community_members",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_community_members_community_account", columnNames = {"community_id", "account_id"})
        },
        indexes = {
                @Index(name = "idx_community_members_community_status", columnList = "community_id, status"),
                @Index(name = "idx_community_members_account", columnList = "account_id")
        })
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class CommunityMemberEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "community_id", nullable = false)
    @NotNull
    private UUID communityId;

    @Column(name = "account_id", nullable = false)
    @NotNull
    private UUID accountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    @NotNull
    private CommunityRole role = CommunityRole.MEMBER;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @NotNull
    private CommunityMemberStatus status = CommunityMemberStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
