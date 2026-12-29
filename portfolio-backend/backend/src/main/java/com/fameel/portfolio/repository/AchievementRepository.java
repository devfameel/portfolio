package com.fameel.portfolio.repository;

import com.fameel.portfolio.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {

    List<Achievement> findByOwner_IdOrderByIdDesc(Long ownerId);

    Optional<Achievement> findByIdAndOwner_Id(Long id, Long ownerId);
}
