package com.fameel.portfolio.dtos;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record AchievementRequest(
        @NotBlank @Size(max = 150) String title,
        @Size(max = 2000) String description,
        LocalDate achievedOn,
        @Size(max = 500) @Pattern(regexp = "https?://[^\\s]+") String linkUrl
) {}
