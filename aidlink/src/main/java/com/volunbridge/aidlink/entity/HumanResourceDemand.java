
package com.volunbridge.aidlink.entity;

import com.volunbridge.aidlink.converter.SkillSetConverter;
import com.volunbridge.aidlink.enums.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "human_resource_demand")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HumanResourceDemand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    @Column(nullable = false)
    private String title;

    @Lob // 對應到 TEXT 型別
    private String description;

    @Column(nullable = false)
    private String address;

    @Column(precision = 10, scale = 7, nullable = false)
    private BigDecimal longitude;

    @Column(precision = 10, scale = 7, nullable = false)
    private BigDecimal latitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskCategory category;

    @Column(name = "people_needed", nullable = false)
    private Integer peopleNeeded;

    @Column(name = "current_people", nullable = false)
    private Integer currentPeople;

    @Enumerated(EnumType.STRING)
    @Column(name = "effort_level", nullable = false)
    private EffortLevel effortLevel;

    @Convert(converter = SkillSetConverter.class)
    private Set<Skill> skills;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "contact_person", nullable = false)
    private String contactPerson;

    @Column(name = "contact_phone", nullable = false)
    private String contactPhone;

    @Column(name = "is_site_safe", nullable = false)
    private boolean isSiteSafe;

    @Column(name = "safety_notes")
    private String safetyNotes;

    @Column(name = "professional_license")
    private String professionalLicense;

    @Column(name = "driver_license")
    private String driverLicense;

    @Column(name = "language")
    private String language;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = TaskStatus.PENDING_VERIFICATION; // 設定預設狀態
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
