package com.fameel.portfolio.dtos;

import jakarta.validation.constraints.*;

public record EducationRequest(
        @NotBlank @Size(max = 150) String institution,
        @NotBlank @Size(max = 150) String degree,
        @NotNull @Min(1) @Max(9999) Integer startYear,
        @Min(1) @Max(9999) Integer endYear,
        @Size(max = 2000) String description,
        @Size(max = 500) @Pattern(regexp = "https?://[^\\s]+") String certificateUrl
) {}
