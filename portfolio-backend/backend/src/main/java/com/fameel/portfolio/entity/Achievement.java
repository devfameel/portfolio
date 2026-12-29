package com.fameel.portfolio.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "achievements")
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    private LocalDate achievedOn;

    @Column(length = 500)
    private String linkUrl;

    protected Achievement() {}

    public Achievement(User owner) {
        this.owner = owner;
    }

    public void update(String title, String description, LocalDate achievedOn, String linkUrl) {
        this.title = title;
        this.description = description;
        this.achievedOn = achievedOn;
        this.linkUrl = linkUrl;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getAchievedOn() { return achievedOn; }
    public String getLinkUrl() { return linkUrl; }
}
