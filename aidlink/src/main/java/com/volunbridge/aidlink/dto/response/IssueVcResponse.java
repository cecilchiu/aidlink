
package com.volunbridge.aidlink.dto.response;

/**
 * 為 Worker 發行 VC 時，回傳給前端的 QR Code 等資訊
 */
public record IssueVcResponse(
    String transactionId,
    String qrCode,
    String deepLink
) {}
