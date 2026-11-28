package com.aeromeet.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="room_messages")
public class RoomMessage {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String roomId;
    @Column(nullable=false) private String author;
    @Column(nullable=false, length=4000) private String text;
    @Column(nullable=false) private Instant sentAt = Instant.now();
    protected RoomMessage() {}
    public RoomMessage(String roomId,String author,String text){this.roomId=roomId;this.author=author;this.text=text;}
    public Long getId(){return id;} public String getRoomId(){return roomId;} public String getAuthor(){return author;} public String getText(){return text;} public Instant getSentAt(){return sentAt;}
}
