package com.returnloop.container.dto;

import com.returnloop.catalog.entity.ContainerMaterial;
import com.returnloop.container.entity.ContainerStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public record ContainerResponse(
        Long id,
        UUID qrCodeUuid,
        Long typeId,
        String typeName,
        ContainerMaterial material,
        Long currentPartnerId,
        String currentPartnerName,
        ContainerStatus status,
        int usageCount,
        LocalDateTime createdAt
) {
}
