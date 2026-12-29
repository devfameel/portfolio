package com.fameel.portfolio.repository;

import com.fameel.portfolio.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EducationRepository extends JpaRepository<Education, Long> {

    List<Education> findByOwner_IdOrderByStartYearDescIdDesc(Long ownerId);

    Optional<Education> findByIdAndOwner_Id(Long id, Long ownerId);
}
