package com.commonroom.social;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "users")
public class UserAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false, unique = true, length = 24) public String username;
    @Column(nullable = false, unique = true, length = 160) public String email;
    @Column(nullable = false) public String passwordHash;
    @Column(nullable = false, length = 60) public String displayName;
    @Column(length = 280) public String bio = "";
    @Column(nullable = false) public Instant createdAt = Instant.now();
    protected UserAccount() {}
    public UserAccount(String username, String email, String passwordHash, String displayName) {
        this.username = username; this.email = email; this.passwordHash = passwordHash; this.displayName = displayName;
    }
}
