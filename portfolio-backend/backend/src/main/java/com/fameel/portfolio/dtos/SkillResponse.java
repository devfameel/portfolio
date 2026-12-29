package com.fameel.portfolio.dtos;

import com.fameel.portfolio.entity.Skill.Category;

public record SkillResponse(Long id, String name, Category category, String level, String photoUrl) {}
