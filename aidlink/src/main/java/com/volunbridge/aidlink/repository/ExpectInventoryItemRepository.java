package com.volunbridge.aidlink.repository;

import com.volunbridge.aidlink.entity.ExpectInventoryItem;
import com.volunbridge.aidlink.enums.ExpectItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpectInventoryItemRepository extends JpaRepository<ExpectInventoryItem, Long> {

    /** 模糊搜尋：名稱、單位、狀態 */
    @Query("SELECT e FROM ExpectInventoryItem e WHERE " +
            "(:itemName IS NULL OR LOWER(e.itemName) LIKE LOWER(CONCAT('%', :itemName, '%'))) AND " +
            "(:unit IS NULL OR LOWER(e.unit) LIKE LOWER(CONCAT('%', :unit, '%'))) AND " +
            "(:status IS NULL OR e.status = :status)")
    List<ExpectInventoryItem> findFilteredExpectItems(String itemName, String unit, ExpectItemStatus status);

    /** 依狀態查詢（例如找出待補足的物資） */
    List<ExpectInventoryItem> findByStatus(ExpectItemStatus status);
}
