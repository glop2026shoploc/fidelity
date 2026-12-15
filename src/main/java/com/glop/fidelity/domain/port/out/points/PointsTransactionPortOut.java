package com.glop.fidelity.domain.port.out.points;

import com.glop.fidelity.domain.model.points.PointsOperationType;
import com.glop.fidelity.domain.model.points.PointsTransactionModel;

import java.util.UUID;

public interface PointsTransactionPortOut {

    boolean existsForOrder(UUID orderId, PointsOperationType type);

    void save(PointsTransactionModel transaction);
}
