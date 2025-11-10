package com.volunbridge.aidlink.dto;

import com.volunbridge.aidlink.enums.TaskStatus;

public record DemandStatusSummaryDTO(
    TaskStatus status,
    Long count
) {}
