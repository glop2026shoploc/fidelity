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
@Table(name = "points_transaction")
public class PointsTransactionEntity {
    @Id @GeneratedValue
    @Column(name = "points_transaction_id")
    private UUID pointsTransactionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private LoyaltyAccountEntity account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_type_id", nullable = false)
    private TransactionTypeEntity transactionType;

    @Column(nullable = false)
    private Integer points;

    @Column(name = "shop_id", nullable = false)
    private UUID shopId;

    @Column(name = "date_transaction", nullable = false)
    private OffsetDateTime dateTransaction;

    @Column(name = "order_id")
    private UUID orderId;

    protected PointsTransactionEntity() { }

    public PointsTransactionEntity(LoyaltyAccountEntity account, TransactionTypeEntity transactionType,
                                   Integer points, UUID shopId) {
        this(account, transactionType, points, shopId, null);
    }

    public PointsTransactionEntity(LoyaltyAccountEntity account, TransactionTypeEntity transactionType,
                                   Integer points, UUID shopId, UUID orderId) {
        this.account = account;
        this.transactionType = transactionType;
        this.points = points;
        this.shopId = shopId;
        this.orderId = orderId;
        this.dateTransaction = OffsetDateTime.now();
    }

    public UUID getPointsTransactionId() { return pointsTransactionId; }
    public LoyaltyAccountEntity getAccount() { return account; }
    public TransactionTypeEntity getTransactionType() { return transactionType; }
    public Integer getPoints() { return points; }
    public UUID getShopId() { return shopId; }
    public OffsetDateTime getDateTransaction() { return dateTransaction; }
    public UUID getOrderId() { return orderId; }
}
