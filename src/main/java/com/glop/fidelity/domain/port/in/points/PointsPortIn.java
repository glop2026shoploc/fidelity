package com.glop.fidelity.domain.port.in.points;

import java.util.UUID;

public interface PointsPortIn {

    int getPointsBalance(UUID clientId);

    void spendPoints(UUID clientId, UUID shopId, UUID orderId, int points);

    void earnPoints(UUID clientId, UUID cityId, UUID shopId, UUID orderId, int points);
}
