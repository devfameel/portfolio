package com.fameel.portfolio.controller;

import com.fameel.portfolio.dtos.ProfileFileResponse;
import com.fameel.portfolio.dtos.ProfileRequest;
import com.fameel.portfolio.dtos.ProfileResponse;
import com.fameel.portfolio.entity.ProfileFile;
import com.fameel.portfolio.entity.ProfileFile.Kind;
import com.fameel.portfolio.security.UserDetailsImpl;
import com.fameel.portfolio.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profiles;

    public ProfileController(ProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping
    public ProfileResponse get(@AuthenticationPrincipal UserDetailsImpl principal) {
        return profiles.get(principal.getUser().getId());
    }

    @PutMapping
    public ProfileResponse save(@AuthenticationPrincipal UserDetailsImpl principal,
                                @Valid @RequestBody ProfileRequest request) {
        return profiles.save(principal.getUser().getId(), request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl principal) {
        profiles.delete(principal.getUser().getId());
    }

    @PostMapping(path = "/{collection:photos|resumes}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileFileResponse> upload(@AuthenticationPrincipal UserDetailsImpl principal,
                                                      @PathVariable String collection,
                                                      @RequestParam("file") MultipartFile file) throws IOException {
        ProfileFileResponse saved = profiles.upload(principal.getUser().getId(), kind(collection), file);
        return ResponseEntity.created(URI.create("/api/profile/" + collection + "/" + saved.id())).body(saved);
    }

    @GetMapping("/{collection:photos|resumes}/{fileId}")
    public ResponseEntity<byte[]> download(@AuthenticationPrincipal UserDetailsImpl principal,
                                           @PathVariable String collection, @PathVariable Long fileId) {
        ProfileFile file = profiles.getFile(principal.getUser().getId(), kind(collection), fileId);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.getFileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(file.getContentType()))
                .contentLength(file.getSize())
                .body(file.getContent());
    }

    @DeleteMapping("/{collection:photos|resumes}/{fileId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetailsImpl principal,
                                       @PathVariable String collection, @PathVariable Long fileId) {
        profiles.deleteFile(principal.getUser().getId(), kind(collection), fileId);
        return ResponseEntity.noContent().build();
    }

    private Kind kind(String collection) {
        return "photos".equals(collection) ? Kind.PHOTO : Kind.RESUME;
    }
}
