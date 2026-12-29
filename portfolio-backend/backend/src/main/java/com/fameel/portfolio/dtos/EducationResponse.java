package com.fameel.portfolio.dtos;

public record EducationResponse(
        Long id,
        String institution,
        String degree,
        Integer startYear,
        Integer endYear,
        String description,
        String certificateUrl
) {}
