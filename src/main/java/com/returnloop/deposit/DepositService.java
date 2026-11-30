package com.returnloop.deposit;

import com.returnloop.catalog.entity.ContainerType;
import com.returnloop.inspection.entity.ConditionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface DepositService {

    /** baseDeposit x material multiplier, chosen by DepositStrategySelector. Scale 2. */
    BigDecimal calculateDeposit(ContainerType type);

    /** ceil(lateMinutes/1440) x dailyLateFee; 0.00 if returnedAt <= dueDate; capped at depositAmount. */
    BigDecimal calculateLatePenalty(BigDecimal depositAmount, ContainerType type, LocalDateTime dueDate, LocalDateTime returnedAt);

    /** PASS 0.00, DAMAGED 50% of deposit, SCRAP 100% of deposit. */
    BigDecimal calculateDamageFee(BigDecimal depositAmount, ConditionStatus condition);
}
