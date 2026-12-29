package com.fameel.portfolio.dtos;

import java.util.List;

public record ProjectResponse(
        Long id,
        String title,
        String description,
        List<String> techStack,
        String githubUrl,
        String liveUrl,
        boolean featured,
        List<String> imageUrls
) {}
