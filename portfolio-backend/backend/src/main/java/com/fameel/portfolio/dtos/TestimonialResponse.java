package com.fameel.portfolio.dtos;

public record TestimonialResponse(
        Long id,
        String authorName,
        String authorRole,
        String quote
) {}
