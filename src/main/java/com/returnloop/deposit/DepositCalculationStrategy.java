package com.returnloop.deposit;

import java.math.BigDecimal;

public interface DepositCalculationStrategy {

    BigDecimal calculate(DepositContext context);
}
