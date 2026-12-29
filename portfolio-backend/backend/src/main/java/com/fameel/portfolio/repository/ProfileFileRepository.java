package com.fameel.portfolio.repository;

import com.fameel.portfolio.dtos.ProfileFileResponse;
import com.fameel.portfolio.entity.ProfileFile;
import com.fameel.portfolio.entity.ProfileFile.Kind;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProfileFileRepository extends JpaRepository<ProfileFile, Long> {

    List<ProfileFileResponse> findByProfile_IdAndKindOrderById(Long profileId, Kind kind);

    Optional<ProfileFile> findByProfile_IdAndKindAndId(Long profileId, Kind kind, Long id);

    boolean existsByProfile_IdAndKindAndId(Long profileId, Kind kind, Long id);

    @Modifying
    @Query("delete from ProfileFile f where f.profile.id = :profileId")
    void deleteForProfile(@Param("profileId") Long profileId);
}
