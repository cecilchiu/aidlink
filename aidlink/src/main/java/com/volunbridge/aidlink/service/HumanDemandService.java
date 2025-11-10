package com.volunbridge.aidlink.service;

import com.volunbridge.aidlink.dto.response.HumanResourceDemandResponse;
import com.volunbridge.aidlink.dto.VerifiedUserDataDto;
import jakarta.servlet.http.HttpServletRequest;

public interface HumanDemandService {

    HumanResourceDemandResponse getRecommendTask(VerifiedUserDataDto userDataDto , HttpServletRequest res);

}
