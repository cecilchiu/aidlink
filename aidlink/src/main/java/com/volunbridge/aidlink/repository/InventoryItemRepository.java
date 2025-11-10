package com.volunbridge.aidlink.repository;

import com.volunbridge.aidlink.entity.InventoryItem;
import com.volunbridge.aidlink.enums.InventoryCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    Optional<InventoryItem> findByItemName(String itemName);

    @Query("SELECT i FROM InventoryItem i WHERE " +
           "(:itemName IS NULL OR LOWER(i.itemName) LIKE LOWER(CONCAT('%', :itemName, '%'))) AND " +
           "(:unit IS NULL OR LOWER(i.unit) LIKE LOWER(CONCAT('%', :unit, '%'))) AND " +
           "(:category IS NULL OR i.category = :category)")
    List<InventoryItem> findFilteredInventoryItems(String itemName, String unit, InventoryCategory category);

    void deleteById(Long id);

    Optional<InventoryItem> findById(Long id);

    @Query("SELECT i FROM InventoryItem i WHERE i.currentStock < i.criticalStock")
    List<InventoryItem> findLowStockItems();

    List<InventoryItem> findByCategoryIn(List<InventoryCategory> categoriesToInclude);
}
