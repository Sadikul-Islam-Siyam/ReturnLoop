package com.returnloop.inspection.dto;

import com.returnloop.inspection.entity.ConditionStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InspectionRequest(
        @NotNull Long borrowId,
        @NotNull ConditionStatus conditionStatus,
        @Size(max = 500) String notes
) {
}
