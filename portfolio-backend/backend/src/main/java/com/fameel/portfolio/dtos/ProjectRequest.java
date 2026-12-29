package com.fameel.portfolio.dtos;

import jakarta.validation.constraints.*;
import java.util.List;

public record ProjectRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotNull @Size(max = 30) List<@NotBlank @Size(max = 100) String> techStack,
        @Size(max = 500) @Pattern(regexp = "https?://[^\\s]+") String githubUrl,
        @Size(max = 500) @Pattern(regexp = "https?://[^\\s]+") String liveUrl,
        boolean featured
) {}
