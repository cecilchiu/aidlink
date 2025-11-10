
package com.volunbridge.aidlink.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.volunbridge.aidlink.entity.Worker;

/**
 * 輪詢「啟用 Worker」狀態時，回傳給前端的 DTO
 */
@JsonInclude(JsonInclude.Include.NON_NULL) // 如果 worker 是 null，則不要在 JSON 中顯示
public record EnrollmentStatusResponse(
    String status, // "PENDING" or "SUCCESS"
    Worker worker
) {}
