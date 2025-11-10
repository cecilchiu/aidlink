package com.volunbridge.aidlink.dto.Request;

import com.volunbridge.aidlink.enums.InventoryCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InventoryAddRequest(
        @NotBlank String itemName,
        @NotNull InventoryCategory category,
        @NotBlank String unit,
        @Min(1) Integer quantity, // Default to 10 if not provided, but ensure it's at least 1
        Integer criticalStock,
        String notes
) {}
