
package com.volunbridge.aidlink.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

// 回傳給前端的 DTO
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UpdateIssuanceStatusResponse(
    String cid,
    String status // e.g., "REVOKED"
) {}
