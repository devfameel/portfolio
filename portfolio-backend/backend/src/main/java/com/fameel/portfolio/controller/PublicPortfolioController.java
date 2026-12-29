package com.fameel.portfolio.controller;

import com.fameel.portfolio.config.PortfolioPublication;
import com.fameel.portfolio.dtos.PublicPortfolioResponse;
import com.fameel.portfolio.entity.ProfileFile.Kind;
import com.fameel.portfolio.service.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(PublicPortfolioService.PATH)
public class PublicPortfolioController {

    private final PublicPortfolioService portfolio;
    private final PortfolioPublication publication;
    private final ProfileService profiles;
    private final ProjectService projects;
    private final SkillService skills;
    private final ExperienceService experiences;

    public PublicPortfolioController(PublicPortfolioService portfolio, PortfolioPublication publication,
                                     ProfileService profiles, ProjectService projects, SkillService skills,
                                     ExperienceService experiences) {
        this.portfolio = portfolio;
        this.publication = publication;
        this.profiles = profiles;
        this.projects = projects;
        this.skills = skills;
        this.experiences = experiences;
    }

    @GetMapping
    public ResponseEntity<PublicPortfolioResponse> get() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(portfolio.get());
    }

    @GetMapping("/portrait")
    public ResponseEntity<byte[]> portrait() {
        Long owner = publishedOwner(publication.photoId() != null);
        var photo = profiles.getFile(owner, Kind.PHOTO, publication.photoId());
        return image(photo.getContentType(), photo.getContent());
    }

    @GetMapping("/resume")
    public ResponseEntity<byte[]> resume() {
        Long owner = publishedOwner(publication.resumeId() != null);
        var file = profiles.getFile(owner, Kind.RESUME, publication.resumeId());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resume.pdf\"")
                .body(file.getContent());
    }

    @GetMapping("/projects/{projectId}/images/{imageId}")
    public ResponseEntity<byte[]> projectImage(@PathVariable Long projectId, @PathVariable Long imageId) {
        Long owner = publishedOwner(publication.projectIds().contains(projectId)
                && publication.projectImageIds().contains(imageId));
        var image = projects.getImage(owner, projectId, imageId);
        return image(image.getContentType(), image.getContent());
    }

    @GetMapping("/skills/{id}/photo")
    public ResponseEntity<byte[]> skillPhoto(@PathVariable Long id) {
        String digest = publication.skillPhotoDigests().get(id);
        Long owner = publishedOwner(publication.skillIds().contains(id) && digest != null);
        var skill = skills.getPhoto(owner, id);
        if (!publication.matchesImage(digest, skill.getPhoto())) throw unpublished();
        return image(skill.getPhotoType(), skill.getPhoto());
    }

    @GetMapping("/experiences/{id}/image")
    public ResponseEntity<byte[]> experienceImage(@PathVariable Long id) {
        String digest = publication.experienceImageDigests().get(id);
        Long owner = publishedOwner(publication.experienceIds().contains(id) && digest != null);
        var experience = experiences.getImage(owner, id);
        if (!publication.matchesImage(digest, experience.getImage())) throw unpublished();
        return image(experience.getImageContentType(), experience.getImage());
    }

    private Long publishedOwner(boolean selected) {
        if (!selected || publication.ownerId() == null) {
            throw unpublished();
        }
        return publication.ownerId();
    }

    private ResponseStatusException unpublished() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "File not published");
    }

    private ResponseEntity<byte[]> image(String type, byte[] content) {
        if (!"image/png".equals(type) && !"image/jpeg".equals(type)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image unavailable");
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(type)).body(content);
    }
}
