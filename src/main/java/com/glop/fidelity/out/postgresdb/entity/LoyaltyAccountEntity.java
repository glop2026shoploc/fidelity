package com.glop.fidelity.out.postgresdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "loyalty_account")
public class LoyaltyAccountEntity {
    @Id @GeneratedValue
    @Column(name = "account_id")
    private UUID accountId;

    @Column(name = "client_id", nullable = false, unique = true)
    private UUID clientId;

    @Column(name = "city_id", nullable = false)
    private UUID cityId;

    @Column(name = "points_balance", nullable = false)
    private Integer pointsBalance = 0;

    @Column(name = "qr_code", nullable = false, unique = true)
    private String qrCode;

    @Column(name = "wallet_balance", nullable = false, precision = 10, scale = 2)
    private BigDecimal walletBalance = BigDecimal.ZERO;

    @Column(name = "is_vfp", nullable = false)
    private boolean vfp;

    @Column(name = "lost_vfp_at")
    private OffsetDateTime lostVfpAt;

    protected LoyaltyAccountEntity() { }

    public LoyaltyAccountEntity(UUID clientId, UUID cityId, String qrCode) {
        this.clientId = clientId;
        this.cityId = cityId;
        this.qrCode = qrCode;
    }

    public UUID getAccountId() { return accountId; }
    public UUID getClientId() { return clientId; }
    public UUID getCityId() { return cityId; }
    public Integer getPointsBalance() { return pointsBalance; }
    public void setPointsBalance(Integer pointsBalance) { this.pointsBalance = pointsBalance; }
}
