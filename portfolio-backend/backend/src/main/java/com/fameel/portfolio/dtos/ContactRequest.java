package com.fameel.portfolio.dtos;

import jakarta.validation.constraints.*;

import java.util.List;

public record ContactRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 500) @Pattern(regexp = "https?://[^\\s]+") String linkedInUrl,
        @Size(max = 500) @Pattern(regexp = "https?://[^\\s]+") String githubUrl,
        @NotNull @Size(max = 20) List<@NotBlank @Size(max = 500) @Pattern(regexp = "https?://[^\\s]+") String> socialLinks
) {}
