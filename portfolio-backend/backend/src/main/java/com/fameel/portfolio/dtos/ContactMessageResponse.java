package com.fameel.portfolio.dtos;

import java.time.Instant;

public record ContactMessageResponse(
        Long id,
        String senderName,
        String senderEmail,
        String message,
        Instant receivedAt
) {}
