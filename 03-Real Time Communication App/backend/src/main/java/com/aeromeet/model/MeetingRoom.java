package com.aeromeet.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="meeting_rooms")
public class MeetingRoom {
    @Id private String id;
    @Column(nullable=false) private String name;
    @Column(nullable=false) private String hostEmail;
    @Column(nullable=false) private Instant createdAt = Instant.now();
    protected MeetingRoom() {}
    public MeetingRoom(String id, String name, String hostEmail) { this.id=id; this.name=name; this.hostEmail=hostEmail; }
    public String getId(){return id;} public String getName(){return name;} public String getHostEmail(){return hostEmail;} public Instant getCreatedAt(){return createdAt;}
}
