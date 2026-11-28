package com.aeromeet.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="app_users")
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true) private String email;
    @Column(nullable=false) private String displayName;
    @Column(nullable=false) private String passwordHash;
    @Column(nullable=false) private Instant createdAt = Instant.now();
    protected AppUser() {}
    public AppUser(String email, String displayName, String passwordHash) { this.email=email; this.displayName=displayName; this.passwordHash=passwordHash; }
    public Long getId(){return id;} public String getEmail(){return email;} public String getDisplayName(){return displayName;} public String getPasswordHash(){return passwordHash;}
}
