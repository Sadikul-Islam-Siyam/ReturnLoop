package com.returnloop.wallet.dto;

import java.math.BigDecimal;

public record WalletBalanceResponse(
        Long userId,
        BigDecimal balance,
        BigDecimal lockedInEscrow,
        String currency
) {
}
