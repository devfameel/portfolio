package com.fameel.portfolio.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "education_entries")
public class Education {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 150)
    private String institution;

    @Column(nullable = false, length = 150)
    private String degree;

    @Column(nullable = false)
    private Integer startYear;

    private Integer endYear;

    @Column(length = 2000)
    private String description;

    @Column(length = 500)
    private String certificateUrl;

    protected Education() {}

    public Education(User owner) {
        this.owner = owner;
    }

    public void update(String institution, String degree, Integer startYear, Integer endYear, String description, String certificateUrl) {
        this.institution = institution;
        this.degree = degree;
        this.startYear = startYear;
        this.endYear = endYear;
        this.description = description;
        this.certificateUrl = certificateUrl;
    }

    public Long getId() { return id; }
    public String getInstitution() { return institution; }
    public String getDegree() { return degree; }
    public Integer getStartYear() { return startYear; }
    public Integer getEndYear() { return endYear; }
    public String getDescription() { return description; }
    public String getCertificateUrl() { return certificateUrl; }
}
