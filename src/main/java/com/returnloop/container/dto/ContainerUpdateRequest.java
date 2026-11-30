package com.returnloop.container.dto;

import jakarta.validation.constraints.NotNull;

public record ContainerUpdateRequest(
        @NotNull Long typeId,
        @NotNull Long partnerId
) {
}
