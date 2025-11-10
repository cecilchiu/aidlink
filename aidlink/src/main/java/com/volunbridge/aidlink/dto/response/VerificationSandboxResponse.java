
package com.volunbridge.aidlink.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record VerificationSandboxResponse(
    String transactionId,
    // 外部 API 回傳的是 qrcodeImage，我們用 JsonProperty 來對應
    @JsonProperty("qrcodeImage")
    String qrCodeImage,
    String authUri
) {}
