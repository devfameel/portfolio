package com.fameel.portfolio.dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record ExperienceRequest(
        @NotBlank @Size(max = 150) String company,
        @NotBlank @Size(max = 150) String role,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @NotNull @Size(max = 30) List<@NotBlank @Size(max = 500) String> responsibilities
) {}
