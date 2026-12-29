package com.fameel.portfolio.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contacts")
public class Contact {

    @Id
    @Column(name = "user_id")
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 500)
    private String linkedInUrl;

    @Column(length = 500)
    private String githubUrl;

    @ElementCollection
    @CollectionTable(name = "contact_social_links", joinColumns = @JoinColumn(name = "contact_id"))
    @OrderColumn(name = "link_order")
    @Column(name = "link_url", nullable = false, length = 500)
    private List<String> socialLinks = new ArrayList<>();

    protected Contact() {}

    public Contact(User owner) {
        this.owner = owner;
    }

    public void update(String email, String linkedInUrl, String githubUrl, List<String> socialLinks) {
        this.email = email;
        this.linkedInUrl = linkedInUrl;
        this.githubUrl = githubUrl;
        this.socialLinks.clear();
        this.socialLinks.addAll(socialLinks);
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public String getGithubUrl() { return githubUrl; }
    public List<String> getSocialLinks() { return socialLinks; }
}
