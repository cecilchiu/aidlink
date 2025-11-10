
package com.volunbridge.aidlink.dto.Request;

import jakarta.validation.constraints.NotBlank;

/**
 * 當 Admin 確認志工已掃碼，前來完成啟用流程時，傳入的請求 DTO
 */
public record CompleteEnrollmentRequest(
    @NotBlank(message = "Transaction ID 不可為空")
    String transactionId
) {}
