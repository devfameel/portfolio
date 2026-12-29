package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.AchievementRequest;
import com.fameel.portfolio.dtos.AchievementResponse;
import com.fameel.portfolio.entity.Achievement;
import com.fameel.portfolio.repository.AchievementRepository;
import com.fameel.portfolio.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AchievementService {

    private final AchievementRepository entries;
    private final UserRepository users;

    public AchievementService(AchievementRepository entries, UserRepository users) {
        this.entries = entries;
        this.users = users;
    }

    public List<AchievementResponse> list(Long ownerId) {
        return entries.findByOwner_IdOrderByIdDesc(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    public AchievementResponse get(Long ownerId, Long id) {
        return toResponse(requireEntry(ownerId, id));
    }

    @Transactional
    public AchievementResponse create(Long ownerId, AchievementRequest request) {
        Achievement entry = new Achievement(users.getReferenceById(ownerId));
        entry.update(request.title(), request.description(), request.achievedOn(), request.linkUrl());
        return toResponse(entries.save(entry));
    }

    @Transactional
    public AchievementResponse update(Long ownerId, Long id, AchievementRequest request) {
        Achievement entry = requireEntry(ownerId, id);
        entry.update(request.title(), request.description(), request.achievedOn(), request.linkUrl());
        return toResponse(entry);
    }

    @Transactional
    public void delete(Long ownerId, Long id) {
        entries.delete(requireEntry(ownerId, id));
    }

    private Achievement requireEntry(Long ownerId, Long id) {
        return entries.findByIdAndOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Achievement not found"));
    }

    private AchievementResponse toResponse(Achievement entry) {
        return new AchievementResponse(entry.getId(), entry.getTitle(), entry.getDescription(), entry.getAchievedOn(), entry.getLinkUrl());
    }
}
