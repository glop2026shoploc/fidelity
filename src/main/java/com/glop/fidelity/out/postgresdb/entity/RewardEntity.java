package com.glop.fidelity.out.postgresdb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "reward")
public class RewardEntity {
    @Id @GeneratedValue
    @Column(name = "reward_id")
    private UUID rewardId;

    @Column(name = "city_id", nullable = false)
    private UUID cityId;

    @Column(name = "shop_id", nullable = false)
    private UUID shopId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "points_cost", nullable = false)
    private Integer pointsCost;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "vfp_only", nullable = false)
    private boolean vfpOnly;

    protected RewardEntity() { }

    public RewardEntity(UUID cityId, UUID shopId, String name, Integer pointsCost) {
        this.cityId = cityId;
        this.shopId = shopId;
        this.name = name;
        this.pointsCost = pointsCost;
    }

    public UUID getRewardId() { return rewardId; }
    public UUID getCityId() { return cityId; }
    public UUID getShopId() { return shopId; }
    public String getName() { return name; }
    public Integer getPointsCost() { return pointsCost; }
    public boolean isActive() { return active; }
    public boolean isVfpOnly() { return vfpOnly; }
}
