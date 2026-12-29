package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.EducationRequest;
import com.fameel.portfolio.dtos.EducationResponse;
import com.fameel.portfolio.security.UserDetailsImpl;
import com.fameel.portfolio.service.EducationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education")
public class EducationController {

    private final EducationService education;

    public EducationController(EducationService education) {
        this.education = education;
    }

    @GetMapping
    public List<EducationResponse> list(@AuthenticationPrincipal UserDetailsImpl principal) {
        return education.list(principal.getUser().getId());
    }

    @GetMapping("/{id}")
    public EducationResponse get(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        return education.get(principal.getUser().getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EducationResponse create(@AuthenticationPrincipal UserDetailsImpl principal,
                                    @Valid @RequestBody EducationRequest request) {
        return education.create(principal.getUser().getId(), request);
    }

    @PutMapping("/{id}")
    public EducationResponse update(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id,
                                    @Valid @RequestBody EducationRequest request) {
        return education.update(principal.getUser().getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        education.delete(principal.getUser().getId(), id);
    }
}
