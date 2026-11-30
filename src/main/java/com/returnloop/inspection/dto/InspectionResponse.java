package com.returnloop.inspection.dto;

import com.returnloop.container.entity.ContainerStatus;
import com.returnloop.inspection.entity.ConditionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InspectionResponse(
        Long id,
        Long borrowId,
        Long containerId,
        ConditionStatus conditionStatus,
        boolean cleaningRequired,
        BigDecimal latePenalty,
        BigDecimal damageFee,
        BigDecimal refundToBuyer,
        ContainerStatus newContainerStatus,
        Long inspectorId,
        String notes,
        LocalDateTime inspectedAt
) {
}
