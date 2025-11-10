package com.volunbridge.aidlink.dto.response;

import com.volunbridge.aidlink.entity.HumanResourceDemand;
import lombok.Data;

import java.util.List;

@Data
public class HumanResourceDemandResponse {
    List<HumanResourceDemand> recommendTask;
    String userPhone;
    String userName;
    String message;
}
