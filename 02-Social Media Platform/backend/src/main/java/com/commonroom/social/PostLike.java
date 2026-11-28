package com.commonroom.social;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "post_likes", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "post_id"}))
public class PostLike {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false) public UserAccount user;
    @ManyToOne(optional = false) public Post post;
    @Column(nullable = false) public Instant createdAt = Instant.now();
    protected PostLike() {}
    public PostLike(UserAccount user, Post post) { this.user = user; this.post = post; }
}
