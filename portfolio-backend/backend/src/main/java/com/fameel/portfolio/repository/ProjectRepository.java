package com.fameel.portfolio.repository;

import com.fameel.portfolio.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwner_IdOrderByFeaturedDescIdDesc(Long userId);

    Optional<Project> findByIdAndOwner_Id(Long id, Long userId);
}
