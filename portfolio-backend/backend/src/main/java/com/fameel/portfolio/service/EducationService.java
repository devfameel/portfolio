package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.EducationRequest;
import com.fameel.portfolio.dtos.EducationResponse;
import com.fameel.portfolio.entity.Education;
import com.fameel.portfolio.entity.User;
import com.fameel.portfolio.repository.EducationRepository;
import com.fameel.portfolio.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EducationService {

    private final EducationRepository education;
    private final UserRepository users;

    public EducationService(EducationRepository education, UserRepository users) {
        this.education = education;
        this.users = users;
    }

    public List<EducationResponse> list(Long ownerId) {
        return education.findByOwner_IdOrderByStartYearDescIdDesc(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    public EducationResponse get(Long ownerId, Long id) {
        return toResponse(requireEntry(ownerId, id));
    }

    @Transactional
    public EducationResponse create(Long ownerId, EducationRequest request) {
        User owner = users.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Education entry = new Education(owner);
        applyRequest(entry, request);
        return toResponse(education.save(entry));
    }

    @Transactional
    public EducationResponse update(Long ownerId, Long id, EducationRequest request) {
        Education entry = requireEntry(ownerId, id);
        applyRequest(entry, request);
        return toResponse(entry);
    }

    @Transactional
    public void delete(Long ownerId, Long id) {
        education.delete(requireEntry(ownerId, id));
    }

    private Education requireEntry(Long ownerId, Long id) {
        return education.findByIdAndOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Education entry not found"));
    }

    private void applyRequest(Education entry, EducationRequest request) {
        if (request.endYear() != null && request.endYear() < request.startYear()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End year must be on or after start year");
        }
        entry.update(request.institution(), request.degree(), request.startYear(), request.endYear(),
                request.description(), request.certificateUrl());
    }

    private EducationResponse toResponse(Education entry) {
        return new EducationResponse(entry.getId(), entry.getInstitution(), entry.getDegree(),
                entry.getStartYear(), entry.getEndYear(), entry.getDescription(), entry.getCertificateUrl());
    }
}
