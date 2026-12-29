package com.fameel.portfolio.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Table(name = "skills")
@DynamicUpdate
public class Skill {

    public enum Category { FRONTEND, BACKEND, TOOLS }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Category category;

    @Column(nullable = false, length = 50)
    private String level;

    @Column(length = 20)
    private String photoType;

    @Lob
    @Column(columnDefinition = "varbinary(max)")
    private byte[] photo;

    protected Skill() {}

    public Skill(Long userId) {
        this.userId = userId;
    }

    public void update(String name, Category category, String level) {
        this.name = name;
        this.category = category;
        this.level = level;
    }

    public void setPhoto(String photoType, byte[] photo) {
        this.photoType = photoType;
        this.photo = photo;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public String getLevel() { return level; }
    public String getPhotoType() { return photoType; }
    public byte[] getPhoto() { return photo; }
}
