package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.ExperienceRequest;
import com.fameel.portfolio.dtos.ExperienceResponse;
import com.fameel.portfolio.entity.Experience;
import com.fameel.portfolio.security.UserDetailsImpl;
import com.fameel.portfolio.service.ExperienceService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/experiences")
public class ExperienceController {

    private final ExperienceService experiences;

    public ExperienceController(ExperienceService experiences) {
        this.experiences = experiences;
    }

    @GetMapping
    public List<ExperienceResponse> list(@AuthenticationPrincipal UserDetailsImpl principal) {
        return experiences.list(principal.getUser().getId());
    }

    @GetMapping("/{id}")
    public ExperienceResponse get(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        return experiences.get(principal.getUser().getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExperienceResponse create(@AuthenticationPrincipal UserDetailsImpl principal,
                                  @Valid @RequestBody ExperienceRequest request) {
        return experiences.create(principal.getUser().getId(), request);
    }

    @PutMapping("/{id}")
    public ExperienceResponse update(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id,
                                  @Valid @RequestBody ExperienceRequest request) {
        return experiences.update(principal.getUser().getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        experiences.delete(principal.getUser().getId(), id);
    }

    @PutMapping(path = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ExperienceResponse uploadImage(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id,
                                          @RequestParam("file") MultipartFile file) throws IOException {
        return experiences.uploadImage(principal.getUser().getId(), id, file);
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@AuthenticationPrincipal UserDetailsImpl principal,
                                           @PathVariable Long id) {
        Experience image = experiences.getImage(principal.getUser().getId(), id);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(image.getImageContentType()))
                .body(image.getImage());
    }

    @DeleteMapping("/{id}/image")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(@AuthenticationPrincipal UserDetailsImpl principal,
                            @PathVariable Long id) {
        experiences.deleteImage(principal.getUser().getId(), id);
    }
}
