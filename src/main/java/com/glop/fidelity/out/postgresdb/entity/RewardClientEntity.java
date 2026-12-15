package com.glop.fidelity.out.postgresdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "reward_client")
public class RewardClientEntity {
    @Id @GeneratedValue
    @Column(name = "redemption_id")
    private UUID redemptionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private LoyaltyAccountEntity account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reward_id", nullable = false)
    private RewardEntity reward;

    @Column(name = "acquired_at", nullable = false)
    private OffsetDateTime acquiredAt;

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    @Column(name = "used_at")
    private OffsetDateTime usedAt;

    protected RewardClientEntity() { }

    public RewardClientEntity(LoyaltyAccountEntity account, RewardEntity reward) {
        this.account = account;
        this.reward = reward;
        this.acquiredAt = OffsetDateTime.now();
    }

    public UUID getRedemptionId() { return redemptionId; }
    public LoyaltyAccountEntity getAccount() { return account; }
    public RewardEntity getReward() { return reward; }
    public OffsetDateTime getAcquiredAt() { return acquiredAt; }
    public OffsetDateTime getExpiresAt() { return expiresAt; }
    public OffsetDateTime getUsedAt() { return usedAt; }
    public void setUsedAt(OffsetDateTime usedAt) { this.usedAt = usedAt; }
}
