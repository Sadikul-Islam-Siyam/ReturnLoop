package com.returnloop.wallet.dto;

import com.returnloop.wallet.entity.LedgerType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LedgerEntryResponse(
        Long id,
        LedgerType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        Long referenceBorrowId,
        String description,
        LocalDateTime createdAt
) {
}
