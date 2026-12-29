package com.fameel.portfolio.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "profiles")
public class Profile {

    @Id
    @Column(name = "user_id")
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(length = 100)
    private String middleName;

    @Column(nullable = false, length = 100)
    private String lastName;

    private String address;

    @Column(length = 150)
    private String title;

    @Column(length = 1000)
    private String bio;

    @Column(length = 150)
    private String location;

    protected Profile() {}

    public Profile(User user) {
        this.user = user;
    }

    public void update(String firstName, String middleName, String lastName, String address,
                       String title, String bio, String location) {
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        this.address = address;
        this.title = title;
        this.bio = bio;
        this.location = location;
    }

    public String getFirstName() { return firstName; }
    public String getMiddleName() { return middleName; }
    public String getLastName() { return lastName; }
    public String getAddress() { return address; }
    public String getTitle() { return title; }
    public String getBio() { return bio; }
    public String getLocation() { return location; }
}
