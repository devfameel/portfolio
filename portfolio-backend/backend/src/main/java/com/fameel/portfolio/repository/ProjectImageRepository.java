package com.fameel.portfolio.repository;

import com.fameel.portfolio.entity.ProjectImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProjectImageRepository extends JpaRepository<ProjectImage, Long> {

    @Query("select i.id from ProjectImage i where i.project.id = :projectId order by i.id")
    List<Long> findIdsByProjectId(Long projectId);

    Optional<ProjectImage> findByIdAndProject_IdAndProject_Owner_Id(Long id, Long projectId, Long userId);
}
