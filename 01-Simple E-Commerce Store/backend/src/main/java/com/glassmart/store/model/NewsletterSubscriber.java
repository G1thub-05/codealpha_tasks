package com.glassmart.store.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="newsletter_subscribers")
public class NewsletterSubscriber {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true) private String email;
    @Column(nullable=false) private Instant subscribedAt=Instant.now();
    protected NewsletterSubscriber() {}
    public NewsletterSubscriber(String email){this.email=email;}
    public Long getId(){return id;} public String getEmail(){return email;} public Instant getSubscribedAt(){return subscribedAt;}
}
