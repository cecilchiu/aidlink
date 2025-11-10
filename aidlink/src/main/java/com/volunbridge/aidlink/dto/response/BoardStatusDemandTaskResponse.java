package com.volunbridge.aidlink.dto.response;

import com.volunbridge.aidlink.entity.HumanResourceDemand;
import com.volunbridge.aidlink.entity.VerifiedUserProfile;
import com.volunbridge.aidlink.entity.VolunteerTaskParticipation;
import lombok.Data;

@Data
public class BoardStatusDemandTaskResponse {

    VolunteerTaskParticipation record;

    HumanResourceDemand task;

    VerifiedUserProfile user;

}
