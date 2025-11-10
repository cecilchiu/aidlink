
package com.volunbridge.aidlink.enums;

public enum TaskStatus {
    PENDING_VERIFICATION, // 待核實
    OPEN,                 // 已核實 / 開放中
    IN_PROGRESS,          // 進行中
    FULL,                 // 已滿員
    COMPLETED,            // 已完成
    EXPIRED,              // 已逾時
    CANCELLED             // 已取消
}
