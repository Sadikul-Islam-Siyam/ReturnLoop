package com.returnloop.container.dto;

import jakarta.validation.constraints.NotNull;

public record ContainerCreateRequest(
        @NotNull Long typeId,
        @NotNull Long partnerId
) {
}
