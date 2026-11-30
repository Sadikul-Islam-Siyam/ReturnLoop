package com.returnloop.catalog.dto;

import com.returnloop.catalog.entity.ContainerMaterial;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ContainerTypeRequest(
        @NotBlank @Size(max = 50) String typeName,
        @NotNull ContainerMaterial material,
        @NotNull @DecimalMin("0.01") BigDecimal baseDeposit,
        @NotNull @DecimalMin("0.00") BigDecimal dailyLateFee,
        @NotNull @Min(1) @Max(30) Integer maxBorrowDays
) {
}
