
package com.volunbridge.aidlink.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.volunbridge.aidlink.entity.HumanResourceDemand;
import com.volunbridge.aidlink.entity.InventoryItem;

import java.util.List;

// 最終回傳給前端的 DTO
@JsonInclude(JsonInclude.Include.NON_NULL) // 如果 data 是 null，則不要在 JSON 中顯示
public record PollingResponseDto(
    String status, // "PENDING" or "SUCCESS"
    String message,
    VerifiedUserDataDto data,
    List<HumanResourceDemand> recommendedTasks,
    List<InventoryItem> inventoryItems

) {}
