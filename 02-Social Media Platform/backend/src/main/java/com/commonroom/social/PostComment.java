package com.commonroom.social;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "comments")
public class PostComment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) public Post post;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) public UserAccount author;
    @Column(nullable = false, length = 500) public String content;
    @Column(nullable = false) public Instant createdAt = Instant.now();
    protected PostComment() {}
    public PostComment(Post post, UserAccount author, String content) { this.post = post; this.author = author; this.content = content; }
}
