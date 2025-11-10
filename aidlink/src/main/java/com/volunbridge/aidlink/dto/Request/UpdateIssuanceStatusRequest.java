
package com.volunbridge.aidlink.dto.Request;

// 接收狀態更新請求的 DTO
public record UpdateIssuanceStatusRequest(
    String cid,
    String action // e.g., "revocation"
) {}
