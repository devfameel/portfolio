package com.fameel.portfolio.service;

import com.fameel.portfolio.config.PortfolioPublication;
import com.fameel.portfolio.config.PortfolioPublication.ContactField;
import com.fameel.portfolio.dtos.*;
import com.fameel.portfolio.dtos.PublicPortfolioResponse.ContactLinks;
import com.fameel.portfolio.dtos.PublicPortfolioResponse.ProfileDetails;
import com.fameel.portfolio.entity.ProfileFile.Kind;
import com.fameel.portfolio.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
public class PublicPortfolioService {

    public static final String PATH = "/api/public/portfolio";

    private final PortfolioPublication publication;
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final ProfileFileRepository files;
    private final ContactRepository contacts;
    private final ProjectRepository projects;
    private final ProjectImageRepository images;
    private final SkillRepository skills;
    private final ExperienceRepository experiences;
    private final EducationRepository education;
    private final AchievementRepository achievements;
    private final BlogPostRepository posts;
    private final TestimonialRepository testimonials;

    public PublicPortfolioService(PortfolioPublication publication, UserRepository users, ProfileRepository profiles,
                                  ProfileFileRepository files, ContactRepository contacts, ProjectRepository projects,
                                  ProjectImageRepository images, SkillRepository skills, ExperienceRepository experiences,
                                  EducationRepository education, AchievementRepository achievements,
                                  BlogPostRepository posts, TestimonialRepository testimonials) {
        this.publication = publication;
        this.users = users;
        this.profiles = profiles;
        this.files = files;
        this.contacts = contacts;
        this.projects = projects;
        this.images = images;
        this.skills = skills;
        this.experiences = experiences;
        this.education = education;
        this.achievements = achievements;
        this.posts = posts;
        this.testimonials = testimonials;
    }

    public PublicPortfolioResponse get() {
        Long owner = publication.ownerId();
        if (owner == null || !users.existsById(owner)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Portfolio has not been published");
        }
        return new PublicPortfolioResponse(profile(owner),
                fileUrl(owner, Kind.PHOTO, publication.photoId(), "portrait"),
                fileUrl(owner, Kind.RESUME, publication.resumeId(), "resume"), contact(owner),
                published(publication.projectIds(), id -> project(owner, id)),
                published(publication.skillIds(), id -> skill(owner, id)),
                published(publication.experienceIds(), id -> experience(owner, id)),
                published(publication.educationIds(), id -> education.findByIdAndOwner_Id(id, owner)
                        .map(e -> new EducationResponse(id, e.getInstitution(), e.getDegree(), e.getStartYear(),
                                e.getEndYear(), e.getDescription(), e.getCertificateUrl()))),
                published(publication.achievementIds(), id -> achievements.findByIdAndOwner_Id(id, owner)
                        .map(a -> new AchievementResponse(id, a.getTitle(), a.getDescription(), a.getAchievedOn(), a.getLinkUrl()))),
                published(publication.blogPostIds(), id -> posts.findByIdAndOwner_Id(id, owner)
                        .map(p -> new BlogPostResponse(id, p.getTitle(), p.getContent()))),
                published(publication.testimonialIds(), id -> testimonials.findByIdAndOwner_Id(id, owner)
                        .map(t -> new TestimonialResponse(id, t.getAuthorName(), t.getAuthorRole(), t.getQuote()))));
    }

    private ProfileDetails profile(Long owner) {
        if (!publication.profile()) return null;
        return profiles.findById(owner).map(p -> {
            String name = Stream.of(p.getFirstName(), p.getMiddleName(), p.getLastName())
                    .filter(part -> part != null && !part.isBlank()).collect(Collectors.joining(" "));
            return new ProfileDetails(name, p.getTitle(), p.getBio(), p.getLocation());
        }).orElse(null);
    }

    private ContactLinks contact(Long owner) {
        var fields = publication.contactFields();
        if (fields.isEmpty()) return null;
        return contacts.findById(owner).map(c -> new ContactLinks(
                fields.contains(ContactField.EMAIL) ? c.getEmail() : null,
                fields.contains(ContactField.LINKEDIN) ? c.getLinkedInUrl() : null,
                fields.contains(ContactField.GITHUB) ? c.getGithubUrl() : null,
                fields.contains(ContactField.SOCIAL) ? List.copyOf(c.getSocialLinks()) : List.of()
        )).orElse(null);
    }

    private Optional<ProjectResponse> project(Long owner, Long id) {
        return projects.findByIdAndOwner_Id(id, owner).map(p -> {
            var urls = images.findIdsByProjectId(id).stream().filter(publication.projectImageIds()::contains)
                    .map(imageId -> PATH + "/projects/" + id + "/images/" + imageId).toList();
            return new ProjectResponse(id, p.getTitle(), p.getDescription(), List.copyOf(p.getTechStack()),
                    p.getGithubUrl(), p.getLiveUrl(), p.getFeatured(), urls);
        });
    }

    private Optional<SkillResponse> skill(Long owner, Long id) {
        return skills.findByIdAndUserId(id, owner).map(s -> new SkillResponse(id, s.getName(), s.getCategory(),
                s.getLevel(), publication.matchesImage(publication.skillPhotoDigests().get(id), s.getPhoto())
                        ? PATH + "/skills/" + id + "/photo" : null));
    }

    private Optional<ExperienceResponse> experience(Long owner, Long id) {
        return experiences.findByIdAndOwner_Id(id, owner).map(e -> new ExperienceResponse(id, e.getCompany(),
                e.getRole(), e.getStartDate(), e.getEndDate(), List.copyOf(e.getResponsibilities()),
                publication.matchesImage(publication.experienceImageDigests().get(id), e.getImage())
                        ? PATH + "/experiences/" + id + "/image" : null));
    }

    private String fileUrl(Long owner, Kind kind, Long id, String path) {
        return id != null && files.existsByProfile_IdAndKindAndId(owner, kind, id) ? PATH + "/" + path : null;
    }

    private static <T> List<T> published(List<Long> ids, Function<Long, Optional<T>> lookup) {
        return ids.stream().distinct().map(lookup).flatMap(Optional::stream).toList();
    }
}
