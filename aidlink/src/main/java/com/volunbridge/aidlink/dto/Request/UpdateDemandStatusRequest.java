
package com.volunbridge.aidlink.dto.Request;

import com.volunbridge.aidlink.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateDemandStatusRequest(
    @NotNull(message = "ID 不可為空")
    Long id,

    @NotNull(message = "狀態不可為空")
    TaskStatus status
) {}
