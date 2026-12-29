package com.fameel.portfolio.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 4000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "project_technologies", joinColumns = @JoinColumn(name = "project_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "technology", nullable = false, length = 100)
    private List<String> techStack = new ArrayList<>();

    @Column(length = 500)
    private String githubUrl;

    @Column(length = 500)
    private String liveUrl;

    private boolean featured;

    @OneToMany(mappedBy = "project", cascade = CascadeType.REMOVE)
    private List<ProjectImage> images = new ArrayList<>();

    protected Project() {}

    public Project(User owner) {
        this.owner = owner;
    }

    public void update(String title, String description, List<String> techStack, String githubUrl, String liveUrl, boolean featured) {
        this.title = title;
        this.description = description;
        this.techStack.clear();
        this.techStack.addAll(techStack);
        this.githubUrl = githubUrl;
        this.liveUrl = liveUrl;
        this.featured = featured;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public List<String> getTechStack() { return techStack; }
    public String getGithubUrl() { return githubUrl; }
    public String getLiveUrl() { return liveUrl; }
    public boolean getFeatured() { return featured; }
}
