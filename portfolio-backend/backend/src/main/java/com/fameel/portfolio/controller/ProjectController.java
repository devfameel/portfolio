package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.ProjectRequest;
import com.fameel.portfolio.dtos.ProjectResponse;
import com.fameel.portfolio.entity.ProjectImage;
import com.fameel.portfolio.security.UserDetailsImpl;
import com.fameel.portfolio.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projects;

    public ProjectController(ProjectService projects) {
        this.projects = projects;
    }

    @GetMapping
    public List<ProjectResponse> list(@AuthenticationPrincipal UserDetailsImpl principal) {
        return projects.list(principal.getUser().getId());
    }

    @GetMapping("/{id}")
    public ProjectResponse get(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        return projects.get(principal.getUser().getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@AuthenticationPrincipal UserDetailsImpl principal,
                                  @Valid @RequestBody ProjectRequest request) {
        return projects.create(principal.getUser().getId(), request);
    }

    @PutMapping("/{id}")
    public ProjectResponse update(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id,
                                  @Valid @RequestBody ProjectRequest request) {
        return projects.update(principal.getUser().getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl principal, @PathVariable Long id) {
        projects.delete(principal.getUser().getId(), id);
    }

    @PostMapping(path = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> addImage(@AuthenticationPrincipal UserDetailsImpl principal,
                                                       @PathVariable Long id,
                                                       @RequestParam("file") MultipartFile file) throws IOException {
        String imageUrl = projects.addImage(principal.getUser().getId(), id, file);
        return ResponseEntity.created(URI.create(imageUrl)).body(Map.of("imageUrl", imageUrl));
    }

    @GetMapping("/{id}/images/{imageId}")
    public ResponseEntity<byte[]> getImage(@AuthenticationPrincipal UserDetailsImpl principal,
                                           @PathVariable Long id, @PathVariable Long imageId) {
        ProjectImage image = projects.getImage(principal.getUser().getId(), id, imageId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(image.getContent());
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(@AuthenticationPrincipal UserDetailsImpl principal,
                            @PathVariable Long id, @PathVariable Long imageId) {
        projects.deleteImage(principal.getUser().getId(), id, imageId);
    }
}
