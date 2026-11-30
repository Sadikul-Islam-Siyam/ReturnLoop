package com.returnloop.borrow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record IssueRequest(
        @NotNull UUID containerQrUuid,
        @NotBlank @Email String buyerEmail
) {
}
