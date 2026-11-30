package com.returnloop.catalog.dto;

import com.returnloop.catalog.entity.ContainerMaterial;
import java.math.BigDecimal;

public record ContainerTypeResponse(
        Long id,
        String typeName,
        ContainerMaterial material,
        BigDecimal baseDeposit,
        BigDecimal dailyLateFee,
        int maxBorrowDays
) {
}
