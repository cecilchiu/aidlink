package com.volunbridge.aidlink.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.volunbridge.aidlink.dto.UserDto;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LoginStatusResponse(
        String status, // "PENDING" or "SUCCESS"
        String accessToken,
        UserDto user, // Add UserDto here
        String message) {}