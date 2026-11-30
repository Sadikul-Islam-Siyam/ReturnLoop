package com.returnloop.partner.dto;

import com.returnloop.catalog.dto.ContainerTypeSummary;
import java.util.List;

public record PartnerResponse(
        Long id,
        Long userId,
        String sellerEmail,
        String businessName,
        String address,
        String contactNumber,
        boolean active,
        List<ContainerTypeSummary> supportedTypes
) {
}
