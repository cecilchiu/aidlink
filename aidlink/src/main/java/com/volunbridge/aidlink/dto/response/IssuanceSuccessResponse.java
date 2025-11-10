
package com.volunbridge.aidlink.dto.response;

// 內部 DTO: 對應發行狀態查詢成功時的回應
public record IssuanceSuccessResponse(
    String credential // JWT Token
) {}
