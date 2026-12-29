package com.fameel.portfolio.dtos;

import jakarta.validation.constraints.*;

public record BlogPostRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 20000) String content
) {}
