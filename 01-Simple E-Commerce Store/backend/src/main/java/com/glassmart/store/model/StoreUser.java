package com.glassmart.store.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.Instant;

@Entity @Table(name = "store_users")
public class StoreUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String password;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    protected StoreUser() {}
    public StoreUser(String name, String email, String password) { this.name=name; this.email=email; this.password=password; }
    public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;}
    @JsonIgnore public String getPassword(){return password;}
}
