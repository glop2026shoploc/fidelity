package com.glop.fidelity.domain.model.points;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PointsTransactionModel {
    private UUID accountId;
    private PointsOperationType type;
    private int points;
    private UUID shopId;
    private UUID orderId;
}
