package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.ExperienceRequest;
import com.fameel.portfolio.dtos.ExperienceResponse;
import com.fameel.portfolio.entity.Experience;
import com.fameel.portfolio.repository.ExperienceRepository;
import com.fameel.portfolio.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ExperienceService {

    private final ExperienceRepository experiences;
    private final UserRepository users;

    public ExperienceService(ExperienceRepository experiences, UserRepository users) {
        this.experiences = experiences;
        this.users = users;
    }

    public List<ExperienceResponse> list(Long userId) {
        return experiences.findByOwner_IdOrderByStartDateDescIdDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public ExperienceResponse get(Long userId, Long id) {
        return toResponse(requireExperience(userId, id));
    }

    @Transactional
    public ExperienceResponse create(Long userId, ExperienceRequest request) {
        var owner = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Experience experience = new Experience(owner);
        applyRequest(experience, request);
        return toResponse(experiences.save(experience));
    }

    @Transactional
    public ExperienceResponse update(Long userId, Long id, ExperienceRequest request) {
        Experience experience = requireExperience(userId, id);
        applyRequest(experience, request);
        return toResponse(experience);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        experiences.delete(requireExperience(userId, id));
    }

    @Transactional
    public ExperienceResponse uploadImage(Long userId, Long id, MultipartFile file) throws IOException {
        Experience experience = requireExperience(userId, id);
        byte[] content = PhotoFormat.read(file);
        experience.setImage(PhotoFormat.contentType(content), content);
        return toResponse(experience);
    }

    public Experience getImage(Long userId, Long id) {
        Experience experience = requireExperience(userId, id);
        if (experience.getImageContentType() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Experience image not found");
        }
        return experience;
    }

    @Transactional
    public void deleteImage(Long userId, Long id) {
        requireExperience(userId, id).setImage(null, null);
    }

    private Experience requireExperience(Long userId, Long id) {
        return experiences.findByIdAndOwner_Id(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Experience not found"));
    }

    private void applyRequest(Experience experience, ExperienceRequest request) {
        if (request.endDate() != null && request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be on or after start date");
        }
        experience.update(request.company(), request.role(), request.startDate(),
                request.endDate(), request.responsibilities());
    }

    private ExperienceResponse toResponse(Experience experience) {
        String imageUrl = experience.getImageContentType() == null ? null :
                "/api/experiences/" + experience.getId() + "/image";
        return new ExperienceResponse(experience.getId(), experience.getCompany(), experience.getRole(),
                experience.getStartDate(), experience.getEndDate(), List.copyOf(experience.getResponsibilities()), imageUrl);
    }
}
