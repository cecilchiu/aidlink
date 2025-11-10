
package com.volunbridge.aidlink.dto.response;

import com.volunbridge.aidlink.dto.CredentialDataDto;

import java.util.List;

// 內部 DTO: 對應第三方 API 的完整成功回應
public record VerificationResultResponse(
    List<CredentialDataDto> data,
    boolean verifyResult,
    String resultDescription,
    String transactionId
) {}
