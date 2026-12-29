package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.SkillRequest;
import com.fameel.portfolio.dtos.SkillResponse;
import com.fameel.portfolio.entity.Skill;
import com.fameel.portfolio.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SkillService {

    private final SkillRepository skills;

    public SkillService(SkillRepository skills) {
        this.skills = skills;
    }

    public List<SkillResponse> list(Long userId) {
        return skills.findByUserIdOrderById(userId).stream()
                .map(skill -> new SkillResponse(skill.getId(), skill.getName(), skill.getCategory(),
                        skill.getLevel(), photoUrl(skill.getId(), skill.getPhotoType())))
                .toList();
    }

    public SkillResponse get(Long userId, Long id) {
        return toResponse(requireSkill(userId, id));
    }

    @Transactional
    public SkillResponse create(Long userId, SkillRequest request) {
        Skill skill = new Skill(userId);
        skill.update(request.name().strip(), request.category(), request.level().strip());
        return toResponse(skills.save(skill));
    }

    @Transactional
    public SkillResponse update(Long userId, Long id, SkillRequest request) {
        Skill skill = requireSkill(userId, id);
        skill.update(request.name().strip(), request.category(), request.level().strip());
        return toResponse(skill);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        skills.delete(requireSkill(userId, id));
    }

    @Transactional
    public SkillResponse uploadPhoto(Long userId, Long id, MultipartFile file) throws IOException {
        Skill skill = requireSkill(userId, id);
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo is empty");
        }

        byte[] content = file.getBytes();
        skill.setPhoto(PhotoFormat.contentType(content), content);
        return toResponse(skill);
    }

    public Skill getPhoto(Long userId, Long id) {
        Skill skill = requireSkill(userId, id);
        if (skill.getPhotoType() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill photo not found");
        }
        return skill;
    }

    private Skill requireSkill(Long userId, Long id) {
        return skills.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found"));
    }

    private SkillResponse toResponse(Skill skill) {
        return new SkillResponse(skill.getId(), skill.getName(), skill.getCategory(), skill.getLevel(),
                photoUrl(skill.getId(), skill.getPhotoType()));
    }

    private String photoUrl(Long id, String photoType) {
        return photoType == null ? null : "/api/skills/" + id + "/photo";
    }
}
