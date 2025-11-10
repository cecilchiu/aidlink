package com.volunbridge.aidlink.entity;

import com.volunbridge.aidlink.enums.ExpectItemStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "expect_inventory_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpectInventoryItem {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 期望物資名稱 */
    @Column(name = "item_name", nullable = false, length = 50)
    private String itemName;

    /** 單位，如箱、包、瓶 */
    @Column(length = 50)
    private String unit;

    /** 備註說明 */
    @Column(length = 255)
    private String notes;

    /** 狀態：PENDING待補足, FULFILLED已補足, CANCELLED取消 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('PENDING','FULFILLED','CANCELLED') DEFAULT 'PENDING'")
    private ExpectItemStatus status = ExpectItemStatus.PENDING;

    /** 建立時間 */
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt = LocalDateTime.now();

    /** 更新時間 */
    @Column(name = "updated_at", columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
