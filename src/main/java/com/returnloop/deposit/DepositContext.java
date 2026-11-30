package com.returnloop.deposit;

import com.returnloop.catalog.entity.ContainerType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DepositContext(ContainerType containerType, BigDecimal depositAmount,
                             LocalDateTime dueDate, LocalDateTime returnedAt) {

    public static DepositContext forDeposit(ContainerType type) {
        return new DepositContext(type, null, null, null);
    }

    public static DepositContext forPenalty(ContainerType type, BigDecimal deposit,
                                            LocalDateTime dueDate, LocalDateTime returnedAt) {
        return new DepositContext(type, deposit, dueDate, returnedAt);
    }
}
