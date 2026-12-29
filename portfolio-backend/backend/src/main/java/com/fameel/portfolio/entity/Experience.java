package com.fameel.portfolio.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "experiences")
@DynamicUpdate
public class Experience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 150)
    private String company;

    @Column(nullable = false, length = 150)
    private String role;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    @ElementCollection
    @CollectionTable(name = "experience_responsibilities", joinColumns = @JoinColumn(name = "experience_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "responsibility", nullable = false, length = 500)
    private List<String> responsibilities = new ArrayList<>();

    @Column(length = 20)
    private String imageContentType;

    @Lob
    @Column(columnDefinition = "varbinary(max)")
    private byte[] image;

    protected Experience() {}

    public Experience(User owner) {
        this.owner = owner;
    }

    public void update(String company, String role, LocalDate startDate, LocalDate endDate, List<String> responsibilities) {
        this.company = company;
        this.role = role;
        this.startDate = startDate;
        this.endDate = endDate;
        this.responsibilities.clear();
        this.responsibilities.addAll(responsibilities);
    }

    public void setImage(String contentType, byte[] image) {
        this.imageContentType = contentType;
        this.image = image;
    }

    public String getImageContentType() { return imageContentType; }
    public byte[] getImage() { return image; }

    public Long getId() { return id; }
    public String getCompany() { return company; }
    public String getRole() { return role; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public List<String> getResponsibilities() { return responsibilities; }
}
