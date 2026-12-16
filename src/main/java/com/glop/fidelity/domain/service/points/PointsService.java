package com.glop.fidelity.domain.service.points;

import com.glop.fidelity.domain.exception.points.InvalidPointsOperationException;
import com.glop.fidelity.domain.exception.NoFidelityAccountException;
import com.glop.fidelity.domain.exception.points.NotEnoughPointsException;
import com.glop.fidelity.domain.model.LoyaltyAccountModel;
import com.glop.fidelity.domain.model.points.PointsOperationType;
import com.glop.fidelity.domain.model.points.PointsTransactionModel;
import com.glop.fidelity.domain.port.in.points.PointsPortIn;
import com.glop.fidelity.domain.port.out.LoyaltyAccountPortOut;
import com.glop.fidelity.domain.port.out.points.PointsTransactionPortOut;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class PointsService implements PointsPortIn {

    private final LoyaltyAccountPortOut loyaltyAccountPortOut;
    private final PointsTransactionPortOut pointsTransactionPortOut;

    @Override
    @Transactional(readOnly = true)
    public int getPointsBalance(UUID clientId) {
        return loyaltyAccountPortOut.findByClientId(clientId)
                .map(LoyaltyAccountModel::getPointsBalance)
                .orElseThrow(NoFidelityAccountException::new);
    }

    @Override
    public void spendPoints(UUID clientId, UUID shopId, UUID orderId, int points) {
        checkOperation(shopId, orderId, points);
        LoyaltyAccountModel account = lockAccount(clientId, null);
        // Appel rejoué par le service commande : la commande est déjà débitée
        if (pointsTransactionPortOut.existsForOrder(orderId, PointsOperationType.REDEEM)) {
            return;
        }
        int balance = account.getPointsBalance();
        if (balance < points) {
            throw new NotEnoughPointsException(balance, points);
        }
        loyaltyAccountPortOut.updatePointsBalance(account.getId(), balance - points);
        pointsTransactionPortOut.save(
                new PointsTransactionModel(account.getId(), PointsOperationType.REDEEM, -points, shopId, orderId));
    }

    @Override
    public void earnPoints(UUID clientId, UUID cityId, UUID shopId, UUID orderId, int points) {
        checkOperation(shopId, orderId, points);
        LoyaltyAccountModel account = lockAccount(clientId, cityId);
        if (pointsTransactionPortOut.existsForOrder(orderId, PointsOperationType.EARN)) {
            return;
        }
        loyaltyAccountPortOut.updatePointsBalance(account.getId(), account.getPointsBalance() + points);
        pointsTransactionPortOut.save(
                new PointsTransactionModel(account.getId(), PointsOperationType.EARN, points, shopId, orderId));
    }

    /**
     * Verrouille le compte du client jusqu'à la fin de la transaction.
     * S'il n'existe pas, il est ouvert dans la ville {@code cityId} ; sans ville, 404.
     */
    private LoyaltyAccountModel lockAccount(UUID clientId, UUID cityId) {
        return loyaltyAccountPortOut.findByClientIdForUpdate(clientId).orElseGet(() -> {
            if (cityId == null) {
                throw new NoFidelityAccountException();
            }
            return loyaltyAccountPortOut.create(clientId, cityId);
        });
    }

    private static void checkOperation(UUID shopId, UUID orderId, int points) {
        if (shopId == null || orderId == null) {
            throw new InvalidPointsOperationException("Le commerce et la commande sont obligatoires.");
        }
        if (points <= 0) {
            throw new InvalidPointsOperationException("Le nombre de points doit être positif.");
        }
    }
}
