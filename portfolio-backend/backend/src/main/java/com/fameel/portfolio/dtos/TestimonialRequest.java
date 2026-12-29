package com.fameel.portfolio.dtos;

import jakarta.validation.constraints.*;

public record TestimonialRequest(
        @NotBlank @Size(max = 150) String authorName,
        @Size(max = 150) String authorRole,
        @NotBlank @Size(max = 2000) String quote
) {}
