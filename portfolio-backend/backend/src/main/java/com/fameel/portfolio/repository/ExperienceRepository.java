package com.fameel.portfolio.repository;

import com.fameel.portfolio.entity.Experience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    List<Experience> findByOwner_IdOrderByStartDateDescIdDesc(Long userId);

    Optional<Experience> findByIdAndOwner_Id(Long id, Long userId);
}
