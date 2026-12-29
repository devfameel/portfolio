package com.fameel.portfolio.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "project_images")
public class ProjectImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false, length = 20)
    private String contentType;

    @Lob
    @Column(nullable = false, columnDefinition = "varbinary(max)")
    private byte[] content;

    protected ProjectImage() {}

    public ProjectImage(Project project, String contentType, byte[] content) {
        this.project = project;
        this.contentType = contentType;
        this.content = content;
    }

    public Long getId() { return id; }
    public String getContentType() { return contentType; }
    public byte[] getContent() { return content; }
}
