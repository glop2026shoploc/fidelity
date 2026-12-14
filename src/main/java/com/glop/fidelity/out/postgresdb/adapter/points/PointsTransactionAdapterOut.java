package com.glop.fidelity.out.postgresdb.adapter.points;

import com.glop.fidelity.domain.model.points.PointsOperationType;
import com.glop.fidelity.domain.model.points.PointsTransactionModel;
import com.glop.fidelity.domain.port.out.points.PointsTransactionPortOut;
import com.glop.fidelity.out.postgresdb.entity.PointsTransactionEntity;
import com.glop.fidelity.out.postgresdb.entity.TransactionTypeEntity;
import com.glop.fidelity.out.postgresdb.repository.LoyaltyAccountRepository;
import com.glop.fidelity.out.postgresdb.repository.PointsTransactionRepository;
import com.glop.fidelity.out.postgresdb.repository.TransactionTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PointsTransactionAdapterOut implements PointsTransactionPortOut {

    private final PointsTransactionRepository pointsTransactionRepository;
    private final TransactionTypeRepository transactionTypeRepository;
    private final LoyaltyAccountRepository loyaltyAccountRepository;

    @Override
    public boolean existsForOrder(UUID orderId, PointsOperationType type) {
        return pointsTransactionRepository.existsByOrderIdAndTransactionType_Name(orderId, type.name());
    }

    @Override
    public void save(PointsTransactionModel transaction) {
        TransactionTypeEntity type = transactionTypeRepository.findByName(transaction.getType().name())
                .orElseThrow(() -> new IllegalStateException("Type de mouvement inconnu : " + transaction.getType()));
        pointsTransactionRepository.save(new PointsTransactionEntity(
                loyaltyAccountRepository.getReferenceById(transaction.getAccountId()),
                type,
                transaction.getPoints(),
                transaction.getShopId(),
                transaction.getOrderId()));
    }
}
