package com.volunbridge.aidlink.entity;

import com.volunbridge.aidlink.enums.RecordStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "volunteer_task_participation")
@Getter
@Setter
public class VolunteerTaskParticipation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "verified_user_profile_id", nullable = false)
    private Long verifiedUserProfileId;

    @Column(name = "human_resource_demand_id", nullable = false)
    private Long humanResourceDemandId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "end_at")
    private LocalDateTime endAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecordStatus status;

}
