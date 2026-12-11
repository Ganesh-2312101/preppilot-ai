package com.preppilot.dto;

public record AuthResponse(
        String token,
        Long userId,
        String fullName,
        String email,
        String targetRole,
        String targetCompanies,
        String experienceLevel,
        Integer weeklyHours,
        String preferredPace,
        Boolean memoryEnabled
) {}
