package com.volunbridge.aidlink.service;

import com.volunbridge.aidlink.dto.Request.InventoryAddRequest;
import com.volunbridge.aidlink.dto.ItemNameAndUnitDto;
import com.volunbridge.aidlink.entity.InventoryItem;
import com.volunbridge.aidlink.entity.VerifiedUserProfile;
import com.volunbridge.aidlink.enums.AdjustInventoryStatus;
import com.volunbridge.aidlink.enums.InventoryCategory;
import com.volunbridge.aidlink.enums.ProfessionalLicense;
import com.volunbridge.aidlink.exception.StockException;
import com.volunbridge.aidlink.repository.InventoryItemRepository;
import com.volunbridge.aidlink.repository.VerifiedUserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class InventoryItemService {

    private final InventoryItemRepository inventoryItemRepository;
    private final VerifiedUserProfileRepository verifiedUserProfileRepository;


    public InventoryItemService(InventoryItemRepository inventoryItemRepository, VerifiedUserProfileRepository verifiedUserProfileRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.verifiedUserProfileRepository = verifiedUserProfileRepository;
    }

    /**
     * 取得所有現有的物資名稱和單位
     * @return List of ItemNameAndUnitDto
     */
    public List<ItemNameAndUnitDto> getAllItemNames() {
        return inventoryItemRepository.findAll().stream()
                .map(item -> new ItemNameAndUnitDto(item.getItemName(), item.getUnit()))
                .collect(Collectors.toList());
    }

    /**
     * 新增或更新物資庫存
     * 如果物資名稱已存在，則增加庫存；否則新增一筆物資紀錄。
     * @param request InventoryAddRequest DTO
     * @return The updated or newly created InventoryItem
     */
    @Transactional
    public InventoryItem addOrUpdateInventory(InventoryAddRequest request) {
        Optional<InventoryItem> existingItem = inventoryItemRepository.findByItemName(request.itemName());

        InventoryItem inventoryItem;
        if (existingItem.isPresent()) {
            // 物資名稱已存在，增加庫存
            inventoryItem = existingItem.get();
            inventoryItem.setCurrentStock(inventoryItem.getCurrentStock() + request.quantity());
            if (request.criticalStock() != null) {
                inventoryItem.setCriticalStock(request.criticalStock());
            }
            inventoryItem.setUpdatedAt(LocalDateTime.now());
        } else {
            // 物資名稱不存在，新增一筆紀錄
            inventoryItem = new InventoryItem();
            inventoryItem.setItemName(request.itemName());
            inventoryItem.setCategory(request.category());
            inventoryItem.setUnit(request.unit());
            inventoryItem.setCurrentStock(request.quantity());
            inventoryItem.setCriticalStock(request.criticalStock()); // 使用 request 中的 criticalStock
            inventoryItem.setNotes(request.notes());
            // createdAt and updatedAt are handled by @PrePersist
        }
        return inventoryItemRepository.save(inventoryItem);
    }

    /**
     * 取得所有物資庫存，可選填 itemName, unit 和 category 進行篩選
     * @param itemName 物資名稱 (可選)
     * @param unit 單位 (可選)
     * @param category 物資類別 (可選)
     * @return List of InventoryItem
     */
    public List<InventoryItem> getAllInventoryItems(String itemName, String unit, InventoryCategory category) {
        return inventoryItemRepository.findFilteredInventoryItems(itemName, unit, category);
    }

    /**
     * 調整物資->扣除或是增加
     */
    public InventoryItem adjustInventoryItems(Long id, AdjustInventoryStatus status, int count) throws Exception {
        Optional<InventoryItem> itemOpt = inventoryItemRepository.findById(id);
        if (itemOpt.isEmpty()) {
            return new InventoryItem();
        }
        InventoryItem item = itemOpt.get();
        int currentStock = item.getCurrentStock() != null ? item.getCurrentStock() : 0;

        if (status == AdjustInventoryStatus.ADD) {
            item.setCurrentStock(currentStock + count);
        } else if (status == AdjustInventoryStatus.DEDUCT) {
            int newStock = currentStock - count;
            if (newStock < 0) {
                throw new StockException("庫存不足，" +item.getItemName()+ "無法扣減 " + count + " 個");
            }
            item.setCurrentStock(newStock);
        }

        item.setUpdatedAt(LocalDateTime.now());
        return inventoryItemRepository.save(item);

    }
    public List<InventoryItem> getWarnInventoryItems() {
        return inventoryItemRepository.findLowStockItems();
    }

    public List<InventoryItem> getInventoryByRole(String phone) {

        Optional<VerifiedUserProfile> user = verifiedUserProfileRepository.findByContactPhone(phone);
        if (user.isEmpty()) {
            return new ArrayList<>();
        }
        boolean userIsMedical = user.get().hasLicense(ProfessionalLicense.MEDICAL);

        List<InventoryCategory> categoriesToSearch = new ArrayList<>();

        categoriesToSearch.add(InventoryCategory.DISASTER_TOOLS);

        if (userIsMedical) {
            categoriesToSearch.add(InventoryCategory.MEDICAL_SUPPLIES);
        }

        return inventoryItemRepository.findByCategoryIn(categoriesToSearch);
    }

}
