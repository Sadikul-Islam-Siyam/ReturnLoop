package com.returnloop.borrow.dto;

import com.returnloop.borrow.entity.BorrowStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record BorrowResponse(
        Long id,
        Long containerId,
        UUID containerQrUuid,
        String typeName,
        Long buyerId,
        String buyerEmail,
        Long issuedByPartnerId,
        String issuedByPartnerName,
        Long returnedToPartnerId,
        String returnedToPartnerName,
        BigDecimal depositAmount,
        BigDecimal penaltyAmount,
        BigDecimal damageFee,
        BigDecimal refundAmount,
        LocalDateTime borrowedAt,
        LocalDateTime dueDate,
        LocalDateTime returnedAt,
        LocalDateTime completedAt,
        BorrowStatus status
) {
}
