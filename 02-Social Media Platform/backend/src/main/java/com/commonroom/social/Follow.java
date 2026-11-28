package com.commonroom.social;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "follows", uniqueConstraints = @UniqueConstraint(columnNames = {"follower_id", "followed_id"}))
public class Follow {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false) public UserAccount follower;
    @ManyToOne(optional = false) public UserAccount followed;
    @Column(nullable = false) public Instant createdAt = Instant.now();
    protected Follow() {}
    public Follow(UserAccount follower, UserAccount followed) { this.follower = follower; this.followed = followed; }
}
