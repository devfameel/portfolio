package com.fameel.portfolio.dtos;

import java.time.LocalDate;

public record AchievementResponse(
        Long id,
        String title,
        String description,
        LocalDate achievedOn,
        String linkUrl
) {}
