package com.volunbridge.aidlink.dto.response;

import com.volunbridge.aidlink.dto.UserDto;

public record LoginResponse(
    String accessToken,
    UserDto user
) {}