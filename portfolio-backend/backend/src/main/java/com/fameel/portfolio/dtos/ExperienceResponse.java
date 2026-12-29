package com.fameel.portfolio.dtos;

import java.time.LocalDate;
import java.util.List;

public record ExperienceResponse(
        Long id,
        String company,
        String role,
        LocalDate startDate,
        LocalDate endDate,
        List<String> responsibilities,
        String imageUrl
) {}
