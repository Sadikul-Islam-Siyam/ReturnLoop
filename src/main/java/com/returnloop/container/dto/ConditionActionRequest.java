package com.returnloop.container.dto;

import com.returnloop.container.ConditionAction;
import jakarta.validation.constraints.NotNull;

public record ConditionActionRequest(
        @NotNull ConditionAction action
) {
}
