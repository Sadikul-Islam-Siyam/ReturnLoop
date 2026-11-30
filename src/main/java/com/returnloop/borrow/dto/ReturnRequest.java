package com.returnloop.borrow.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ReturnRequest(
        @NotNull UUID containerQrUuid
) {
}
