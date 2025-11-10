
package com.volunbridge.aidlink.entity;

import com.volunbridge.aidlink.enums.TaskStatus; // 將來可能會需要 Worker 自己的狀態 Enum
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "workers")
@Getter
@Setter
@Data
public class Worker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "contact_phone", nullable = false, unique = true)
    private String contactPhone;

    @Column(nullable = false)
    private String status;

    @Column(name = "worker_vc_transaction_id")
    private String workerVcTransactionId;

    @Column(name = "worker_vc_cid")
    private String workerVcCid;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 動態產生符合格式的 Worker ID (7位數，不足補0)
     * 這個欄位不會對應到資料庫的任何一個欄位
     * @return a {@link java.lang.String} object.
     */
    @Transient // 告訴 JPA 不要將這個欄位映射到資料庫
    public String getWorkerId() {
        if (this.id == null) {
            return null;
        }
        return String.format("%07d", this.id);
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "PENDING_VC_ISSUANCE"; // 預設狀態
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
