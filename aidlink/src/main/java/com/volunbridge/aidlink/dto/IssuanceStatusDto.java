
package com.volunbridge.aidlink.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

// 回傳給前端的 DTO
@JsonInclude(JsonInclude.Include.NON_NULL) // 如果 cid 是 null，則不要在 JSON 中顯示
public record IssuanceStatusDto(
    String status, // "PENDING" or "SUCCESS"
    String cid
) {}
