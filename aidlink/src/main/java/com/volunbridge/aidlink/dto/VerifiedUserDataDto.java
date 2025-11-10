
package com.volunbridge.aidlink.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

// 前端用 DTO: 欄位明確，結構乾淨
public record VerifiedUserDataDto(
        String name,
        String rocBirthday,
        String registeredAddress,
        String contactPhone,
        String bloodType,
        String nationalIdNo,
        String professionalLicense,
        String driverLicense,
        String specialSkill,
        String effortLevel,
        String language,
        String emergencyContact,
        String emergencyContactPhone
) {}
