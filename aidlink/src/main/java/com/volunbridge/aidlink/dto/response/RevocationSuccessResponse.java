
package com.volunbridge.aidlink.dto.response;

// 內部 DTO: 對應第三方撤銷 API 的成功回應
public record RevocationSuccessResponse(
    String credentialStatus // e.g., "REVOKED"
) {}
