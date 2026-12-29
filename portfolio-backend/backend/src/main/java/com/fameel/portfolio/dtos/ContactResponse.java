package com.fameel.portfolio.dtos;

import java.util.List;

public record ContactResponse(
        Long ownerId,
        String email,
        String linkedInUrl,
        String githubUrl,
        List<String> socialLinks
) {}
