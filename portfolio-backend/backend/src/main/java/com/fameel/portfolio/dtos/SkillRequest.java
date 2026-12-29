package com.fameel.portfolio.dtos;

import com.fameel.portfolio.entity.Skill.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SkillRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull Category category,
        @NotBlank @Size(max = 50) String level
) {}
