package com.returnloop.partner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record PartnerRequest(
        @NotNull Long userId,
        @NotBlank @Size(max = 100) String businessName,
        @NotBlank String address,
        @Size(max = 20) String contactNumber,
        Set<Long> supportedTypeIds
) {
}
