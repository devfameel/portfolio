package com.fameel.portfolio.dtos;

import java.util.List;

public record ProfileResponse(
        String firstName,
        String middleName,
        String lastName,
        String address,
        String title,
        String bio,
        String location,
        List<ProfileFileResponse> photos,
        List<ProfileFileResponse> resumes
) {}
