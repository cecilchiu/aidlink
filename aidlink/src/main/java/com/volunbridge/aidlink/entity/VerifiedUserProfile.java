
package com.volunbridge.aidlink.entity;

import com.volunbridge.aidlink.dto.VerifiedUserDataDto;
import com.volunbridge.aidlink.enums.ProfessionalLicense;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Set;

@Entity
@Table(name = "verified_user_profile")
@Getter
@Setter
@NoArgsConstructor
public class VerifiedUserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "base_profile_id")
    private Long baseProfileId;

    private String name;

    @Column(name = "national_id_no", nullable = false, unique = true, length = 20)
    private String nationalIdNo;

    @Column(name = "roc_birthday")
    private String rocBirthday;

    @Column(name = "registered_address")
    private String registeredAddress;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(name = "blood_type")
    private String bloodType;

    @Column(name = "professional_license", length = 32)
    private String professionalLicense;

    @Column(name = "driver_license", length = 32)
    private String driverLicense;

    @Column(name = "special_skill", length = 54)
    private String specialSkill;

    @Column(name = "effort_level", nullable = false, length = 50)
    private String effortLevel;

    @Column(name = "language", length = 32)
    private String language;

    @Column(name = "emergency_contact", nullable = false, length = 50)
    private String emergencyContact;

    @Column(name = "emergency_contact_phone", nullable = false, length = 50)
    private String emergencyContactPhone;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public VerifiedUserProfile(Long baseProfileId, VerifiedUserDataDto dto) {
        this.baseProfileId = baseProfileId;
        this.nationalIdNo = dto.nationalIdNo();
        this.name = dto.name();
        this.rocBirthday = dto.rocBirthday();
        this.registeredAddress = dto.registeredAddress();
        this.contactPhone = dto.contactPhone();
        this.bloodType = dto.bloodType();
        this.professionalLicense = dto.professionalLicense();
        this.driverLicense = dto.driverLicense();
        this.specialSkill = dto.specialSkill();
        this.effortLevel = dto.effortLevel();
        this.language = dto.language();
        this.emergencyContact = dto.emergencyContact();
        this.emergencyContactPhone = dto.emergencyContactPhone();
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * [輔助方法]
     * 檢查此用戶是否擁有特定的執照。
     * 我們手動解析 professionalLicense 字串。
     * * @param licenseToCHeck 要檢查的 Enum (例如 ProfessionalLicense.MEDICAL)
     * @return 如果字串中包含該執照的名稱，則回傳 true
     */
    @Transient
    public boolean hasLicense(ProfessionalLicense licenseToCheck) {
        if (this.professionalLicense == null || this.professionalLicense.trim().isEmpty()) {
            return false;
        }
        String licenseNameToCheck = licenseToCheck.getName();

        String[] licenses = this.professionalLicense.split(",");

        return Arrays.stream(licenses)
                .map(String::trim)
                .anyMatch(name -> name.equals(licenseNameToCheck));
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
