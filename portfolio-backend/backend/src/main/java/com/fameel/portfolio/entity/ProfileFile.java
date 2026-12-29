package com.fameel.portfolio.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "profile_files")
public class ProfileFile {

    public enum Kind { PHOTO, RESUME }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Kind kind;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false, length = 64)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long size;

    @Lob
    @Column(nullable = false, columnDefinition = "varbinary(max)")
    private byte[] content;

    protected ProfileFile() {}

    public ProfileFile(Profile profile, Kind kind, String fileName, String contentType, byte[] content) {
        this.profile = profile;
        this.kind = kind;
        this.fileName = fileName;
        this.contentType = contentType;
        this.size = content.length;
        this.content = content;
    }

    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public String getContentType() { return contentType; }
    public long getSize() { return size; }
    public byte[] getContent() { return content; }
}
