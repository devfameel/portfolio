package com.fameel.portfolio.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "testimonials")
public class Testimonial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 150)
    private String authorName;

    @Column(length = 150)
    private String authorRole;

    @Column(nullable = false, length = 2000)
    private String quote;

    protected Testimonial() {}

    public Testimonial(User owner) {
        this.owner = owner;
    }

    public void update(String authorName, String authorRole, String quote) {
        this.authorName = authorName;
        this.authorRole = authorRole;
        this.quote = quote;
    }

    public Long getId() { return id; }
    public String getAuthorName() { return authorName; }
    public String getAuthorRole() { return authorRole; }
    public String getQuote() { return quote; }
}
