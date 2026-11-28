package com.commonroom.social;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "posts")
public class Post {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) public UserAccount author;
    @Column(nullable = false, length = 1200) public String content;
    @Column(nullable = false) public Instant createdAt = Instant.now();
    protected Post() {}
    public Post(UserAccount author, String content) { this.author = author; this.content = content; }
}
