package com.fameel.portfolio.service;

import com.fameel.portfolio.dtos.ProjectRequest;
import com.fameel.portfolio.dtos.ProjectResponse;
import com.fameel.portfolio.entity.Project;
import com.fameel.portfolio.entity.ProjectImage;
import com.fameel.portfolio.repository.ProjectImageRepository;
import com.fameel.portfolio.repository.ProjectRepository;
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
public class ProjectService {

    private final ProjectRepository projects;
    private final UserRepository users;
    private final ProjectImageRepository images;

    public ProjectService(ProjectRepository projects, UserRepository users, ProjectImageRepository images) {
        this.projects = projects;
        this.users = users;
        this.images = images;
    }

    public List<ProjectResponse> list(Long userId) {
        return projects.findByOwner_IdOrderByFeaturedDescIdDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public ProjectResponse get(Long userId, Long id) {
        return toResponse(requireProject(userId, id));
    }

    @Transactional
    public ProjectResponse create(Long userId, ProjectRequest request) {
        var owner = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Project project = new Project(owner);
        applyRequest(project, request);
        return toResponse(projects.save(project));
    }

    @Transactional
    public ProjectResponse update(Long userId, Long id, ProjectRequest request) {
        Project project = requireProject(userId, id);
        applyRequest(project, request);
        return toResponse(project);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        projects.delete(requireProject(userId, id));
    }

    @Transactional
    public String addImage(Long userId, Long id, MultipartFile file) throws IOException {
        Project project = requireProject(userId, id);
        byte[] content = PhotoFormat.read(file);
        ProjectImage image = images.save(new ProjectImage(project, PhotoFormat.contentType(content), content));
        return imageUrl(id, image.getId());
    }

    public ProjectImage getImage(Long userId, Long id, Long imageId) {
        return images.findByIdAndProject_IdAndProject_Owner_Id(imageId, id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project image not found"));
    }

    @Transactional
    public void deleteImage(Long userId, Long id, Long imageId) {
        images.delete(getImage(userId, id, imageId));
    }

    private Project requireProject(Long userId, Long id) {
        return projects.findByIdAndOwner_Id(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private void applyRequest(Project project, ProjectRequest request) {
        project.update(request.title(), request.description(), request.techStack(),
                request.githubUrl(), request.liveUrl(), request.featured());
    }

    private ProjectResponse toResponse(Project project) {
        List<String> imageUrls = images.findIdsByProjectId(project.getId()).stream()
                .map(imageId -> imageUrl(project.getId(), imageId))
                .toList();
        return new ProjectResponse(project.getId(), project.getTitle(), project.getDescription(),
                List.copyOf(project.getTechStack()), project.getGithubUrl(), project.getLiveUrl(), project.getFeatured(), imageUrls);
    }

    private String imageUrl(Long projectId, Long imageId) {
        return "/api/projects/" + projectId + "/images/" + imageId;
    }
}
