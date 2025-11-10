package com.volunbridge.aidlink.entity;

import com.volunbridge.aidlink.enums.InventoryCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING) // Store enum as String in DB
    private InventoryCategory category;
    @Column(name = "item_name", nullable = false, unique = true)
    private String itemName;

    @Column(nullable = false)
    private String unit;

    @Column(name = "current_stock", nullable = false)
    private Integer currentStock;

    @Column(name = "critical_stock", nullable = false)
    private Integer criticalStock;

    @Column(name = "notes")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
