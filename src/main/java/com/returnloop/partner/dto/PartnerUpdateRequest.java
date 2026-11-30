package com.returnloop.partner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record PartnerUpdateRequest(
        @NotBlank @Size(max = 100) String businessName,
        @NotBlank String address,
        @Size(max = 20) String contactNumber,
        Set<Long> supportedTypeIds,
        Boolean active
) {
}
