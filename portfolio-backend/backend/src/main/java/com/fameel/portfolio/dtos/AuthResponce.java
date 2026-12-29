package com.fameel.portfolio.dtos;

public record AuthResponce(
        String token,
        String tokenType,
        String name,
        String email,
        String role
) {}
