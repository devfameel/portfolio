package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.SkillRequest;
import com.fameel.portfolio.dtos.SkillResponse;
import com.fameel.portfolio.entity.Skill;
import com.fameel.portfolio.security.UserDetailsImpl;
import com.fameel.portfolio.service.SkillService;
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
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skills;

    public SkillController(SkillService skills) {
        this.skills = skills;
    }

    @GetMapping
    public List<SkillResponse> list(@AuthenticationPrincipal UserDetailsImpl principal) {
        return skills.list(principal.getUser().getId());
    }

    @GetMapping("/{id}")
    public SkillResponse get(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        return skills.get(principal.getUser().getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SkillResponse create(@AuthenticationPrincipal UserDetailsImpl principal,
                                @Valid @RequestBody SkillRequest request) {
        return skills.create(principal.getUser().getId(), request);
    }

    @PutMapping("/{id}")
    public SkillResponse update(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id,
                                @Valid @RequestBody SkillRequest request) {
        return skills.update(principal.getUser().getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        skills.delete(principal.getUser().getId(), id);
    }

    @PutMapping(path = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SkillResponse uploadPhoto(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id,
                                     @RequestParam("file") MultipartFile file) throws IOException {
        return skills.uploadPhoto(principal.getUser().getId(), id, file);
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getPhoto(@AuthenticationPrincipal UserDetailsImpl principal,
                                           @PathVariable Long id) {
        Skill skill = skills.getPhoto(principal.getUser().getId(), id);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(skill.getPhotoType()))
                .body(skill.getPhoto());
    }
}
