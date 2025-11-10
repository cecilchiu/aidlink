package com.volunbridge.aidlink.repository;

import com.volunbridge.aidlink.entity.VolunteerTaskParticipation;
import com.volunbridge.aidlink.enums.RecordStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VolunteerTaskParticipationRepository extends JpaRepository<VolunteerTaskParticipation, Long> {

    Optional<VolunteerTaskParticipation> findFirstByVerifiedUserProfileIdAndStatus(Long verifiedUserProfileId, RecordStatus status);

    List<VolunteerTaskParticipation> findByHumanResourceDemandIdAndStatusIn(Long humanResourceDemandId, List<RecordStatus> status);

    List<VolunteerTaskParticipation> findByStatusAndCreatedAtBefore(RecordStatus status, LocalDateTime time);
}
