
package com.volunbridge.aidlink.dto;

import java.util.List;

// 內部 DTO: 對應 data 陣列中的物件
public record CredentialDataDto(
    String credentialType,
    List<ClaimDto> claims
) {}
