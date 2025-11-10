package com.volunbridge.aidlink.controller;

import com.volunbridge.aidlink.dto.Request.InventoryAddRequest;
import com.volunbridge.aidlink.dto.ItemNameAndUnitDto;
import com.volunbridge.aidlink.entity.InventoryItem;
import com.volunbridge.aidlink.enums.AdjustInventoryStatus;
import com.volunbridge.aidlink.enums.InventoryCategory;
import com.volunbridge.aidlink.service.InventoryItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "6. 物資庫存管理 (Inventory Management)")
@RestController
@RequestMapping("/api/inventory")
@SecurityRequirement(name = "bearerAuth")
public class InventoryController {

    private final InventoryItemService inventoryItemService;

    public InventoryController(InventoryItemService inventoryItemService) {
        this.inventoryItemService = inventoryItemService;
    }

    @Operation(summary = "取得所有物資名稱和單位", description = "獲取資料庫中所有不重複的物資名稱和其對應的單位，主要用於前端輸入時的自動完成建議。僅限 Admin 或 Worker 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取列表"),
            @ApiResponse(responseCode = "403", description = "權限不足")
    })
    @GetMapping("/item-names")
    @PreAuthorize("hasAnyRole('ROLE_WORKER', 'ROLE_ADMIN')")
    public ResponseEntity<List<ItemNameAndUnitDto>> getAllItemNames() {
        List<ItemNameAndUnitDto> itemNames = inventoryItemService.getAllItemNames();
        return ResponseEntity.ok(itemNames);
    }

    @Operation(summary = "新增或更新物資庫存", description = "如果物資已存在，則增加其庫存數量；如果為新物資，則建立一筆新的物資紀錄。同時可以設定或更新警戒庫存。僅限 Admin 或 Worker 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功新增或更新"),
            @ApiResponse(responseCode = "400", description = "輸入資料格式錯誤"),
            @ApiResponse(responseCode = "403", description = "權限不足")
    })
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('ROLE_WORKER', 'ROLE_ADMIN')")
    public ResponseEntity<InventoryItem> addOrUpdateInventory(@Valid @RequestBody InventoryAddRequest request) {
        // Default quantity to 10 if not provided or less than 1
        Integer quantity = (request.quantity() == null || request.quantity() < 1) ? 10 : request.quantity();
        // Default criticalStock to 10 if not provided or less than 0
        Integer criticalStock = (request.criticalStock() == null || request.criticalStock() < 0) ? 10 : request.criticalStock();
        InventoryAddRequest finalRequest = new InventoryAddRequest(request.itemName(), request.category(), request.unit(), quantity, criticalStock, request.notes());

        InventoryItem updatedItem = inventoryItemService.addOrUpdateInventory(finalRequest);
        return ResponseEntity.ok(updatedItem);
    }

    @Operation(summary = "篩選查詢物資庫存", description = "可以根據物資名稱、單位、類別等條件來查詢物資列表。僅限 Admin 或 Worker 操作。")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功獲取列表"),
            @ApiResponse(responseCode = "403", description = "權限不足")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ROLE_WORKER', 'ROLE_ADMIN')")
    public ResponseEntity<List<InventoryItem>> getAllInventoryItems(
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) InventoryCategory category) {
        List<InventoryItem> inventoryItems = inventoryItemService.getAllInventoryItems(itemName, unit, category);
        return ResponseEntity.ok(inventoryItems);
    }


    @GetMapping("/adjust/inventory")
    public ResponseEntity<InventoryItem> adjustInventoryItems(
            @RequestParam Long id,
            @RequestParam AdjustInventoryStatus status,
            @RequestParam int count) throws Exception {
        InventoryItem updated = inventoryItemService.adjustInventoryItems(id, status, count);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/warn/inventory")
    public ResponseEntity<List<InventoryItem>> adjustInventoryItems() {
        List<InventoryItem> updated = inventoryItemService.getWarnInventoryItems();
        return ResponseEntity.ok(updated);
    }

}
