package com.returnloop.event;

import com.returnloop.inspection.entity.ConditionStatus;
import java.math.BigDecimal;

public record InspectionCompletedEvent(Long borrowId, Long buyerId, Long containerId, ConditionStatus condition,
                                       BigDecimal depositAmount, BigDecimal latePenalty, BigDecimal damageFee,
                                       BigDecimal totalDeduction, BigDecimal refundAmount) {
}
