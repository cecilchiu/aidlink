package com.volunbridge.aidlink.dto;

import com.volunbridge.aidlink.enums.EffortLevel;
import com.volunbridge.aidlink.enums.Skill;
import com.volunbridge.aidlink.enums.TaskCategory;
import com.volunbridge.aidlink.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HumanResourceDemandDto {

    private Long id;
    private TaskStatus status;
    private String title;
    private String description;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private TaskCategory category;
    private Integer peopleNeeded;
    private EffortLevel effortLevel;
    private String  skills;
    private String  professionalLicense;
    private String  driverLicense;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String contactPerson;
    private String contactPhone;
    private boolean isSiteSafe;
    private String safetyNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
