package com.fameel.portfolio.dtos;

import jakarta.validation.constraints.*;

public record ContactMessageRequest(
        @NotBlank @Size(max = 150) String senderName,
        @NotBlank @Email @Size(max = 254) String senderEmail,
        @NotBlank @Size(max = 4000) String message
) {}
