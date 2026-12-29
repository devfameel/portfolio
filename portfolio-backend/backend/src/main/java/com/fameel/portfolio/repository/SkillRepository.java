package com.fameel.portfolio.repository;

import com.fameel.portfolio.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    interface Summary {
        Long getId();
        String getName();
        Skill.Category getCategory();
        String getLevel();
        String getPhotoType();
    }

    List<Summary> findByUserIdOrderById(Long userId);

    Optional<Skill> findByIdAndUserId(Long id, Long userId);
}
