package com.fameel.portfolio.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
        @NotBlank @Size(max = 100) String firstName,
        @Size(max = 100) String middleName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 255) String address,
        @Size(max = 150) String title,
        @Size(max = 1000) String bio,
        @Size(max = 150) String location
) {}
