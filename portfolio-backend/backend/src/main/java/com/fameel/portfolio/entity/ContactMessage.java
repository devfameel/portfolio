package com.fameel.portfolio.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "contact_messages")
public class ContactMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 150)
    private String senderName;

    @Column(nullable = false, length = 254)
    private String senderEmail;

    @Column(nullable = false, length = 4000)
    private String message;

    @Column(nullable = false)
    private Instant receivedAt;

    protected ContactMessage() {}

    public ContactMessage(User owner, String senderName, String senderEmail, String message) {
        this.owner = owner;
        this.senderName = senderName;
        this.senderEmail = senderEmail;
        this.message = message;
        this.receivedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getSenderName() { return senderName; }
    public String getSenderEmail() { return senderEmail; }
    public String getMessage() { return message; }
    public Instant getReceivedAt() { return receivedAt; }
}
