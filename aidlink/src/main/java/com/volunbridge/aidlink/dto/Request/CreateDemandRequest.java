
package com.volunbridge.aidlink.dto.Request;

import com.volunbridge.aidlink.enums.EffortLevel;
import com.volunbridge.aidlink.enums.Skill;
import com.volunbridge.aidlink.enums.TaskCategory;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

public record CreateDemandRequest(
    @NotBlank(message = "事件標題不可為空")
    String title,

    String description,

    @NotBlank(message = "地址不可為空")
    String address,

    @NotNull(message = "經度不可為空")
    BigDecimal longitude,

    @NotNull(message = "緯度不可為空")
    BigDecimal latitude,

    @NotNull(message = "需求類型不可為空")
    TaskCategory category,

    @NotNull(message = "需求人數不可為空")
    @Min(value = 1, message = "需求人數至少為 1")
    Integer peopleNeeded,

    @NotNull(message = "體力要求不可為空")
    EffortLevel effortLevel,

    Integer weightRequirementKg,

    Set<Skill> skills,

    @NotNull(message = "預計開始時間不可為空")
    LocalDateTime startTime,

    @NotNull(message = "預計結束時間不可為空")
    LocalDateTime endTime,

    @NotBlank(message = "通報人名稱不可為空")
    String contactPerson,

    @NotBlank(message = "通報人電話不可為空")
    String contactPhone,

    @NotNull(message = "必須說明現場是否安全")
    Boolean isSiteSafe,

    String safetyNotes
) {}
