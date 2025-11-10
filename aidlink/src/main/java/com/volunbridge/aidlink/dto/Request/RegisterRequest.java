package com.volunbridge.aidlink.dto.Request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.volunbridge.aidlink.enums.DriverLicense;
import com.volunbridge.aidlink.enums.ProfessionalLicense;
import com.volunbridge.aidlink.enums.EffortLevel;
import com.volunbridge.aidlink.enums.Language;

/**
 * 註冊所需資料
 */
public record RegisterRequest(
    String name,

    @JsonProperty("roc_birthday") // 對應到外部 API 的 snake_case
    String rocBirthday,

    @JsonProperty("registered_address")
    String registeredAddress,

    @JsonProperty("contact_phone")
    String contactPhone,

    @JsonProperty("blood_type")
    String bloodType,

    @JsonProperty("national_id_no")
    String nationalIdNo,
    /**
     * @see ProfessionalLicense
     */
    @JsonProperty("professional_license")
    String professionalLicense,
    /**
     * @see DriverLicense
     */
    @JsonProperty("driver_license")
    String driverLicense,

    @JsonProperty("special_skill")
    String specialSkill,

    /**
     * @see EffortLevel
     */
    @JsonProperty("effort_level")
    EffortLevel effortLevel,

    /**
     * @see Language
     */
    String language,

    @JsonProperty("emergency_contact")
    String emergencyContact,

    @JsonProperty("emergency_contact_phone")
    String emergencyContactPhone
) {
}