package com.returnloop.wallet.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TopUpRequest(
        @NotNull @DecimalMin("1.00") @DecimalMax("10000.00") BigDecimal amount
) {
}
