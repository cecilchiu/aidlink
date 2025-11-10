
package com.volunbridge.aidlink.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 當 Admin 請求「啟用新 Worker」的 QR Code 時，回傳給前端的 DTO
 */
public record EnrollmentRequestResponse(
    String transactionId,
    @JsonProperty("qrcodeImage")
    String qrCodeImage,
    String authUri
) {}
