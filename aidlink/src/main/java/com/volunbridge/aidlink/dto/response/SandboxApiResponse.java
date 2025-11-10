
package com.volunbridge.aidlink.dto.response;

public record SandboxApiResponse(
    String transactionId,
    String qrCode,
    String deepLink
) {}
