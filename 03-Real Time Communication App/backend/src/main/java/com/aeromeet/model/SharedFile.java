package com.aeromeet.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="shared_files")
public class SharedFile {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String roomId;
    @Column(nullable=false) private String originalName;
    @Column(nullable=false,unique=true) private String storageKey;
    @Column(nullable=false) private String contentType;
    @Column(nullable=false) private long size;
    @Column(nullable=false) private String uploadedBy;
    @Column(nullable=false) private Instant createdAt=Instant.now();
    protected SharedFile(){}
    public SharedFile(String roomId,String originalName,String storageKey,String contentType,long size,String uploadedBy){this.roomId=roomId;this.originalName=originalName;this.storageKey=storageKey;this.contentType=contentType;this.size=size;this.uploadedBy=uploadedBy;}
    public Long getId(){return id;} public String getRoomId(){return roomId;} public String getOriginalName(){return originalName;} public String getStorageKey(){return storageKey;} public String getContentType(){return contentType;} public long getSize(){return size;} public String getUploadedBy(){return uploadedBy;} public Instant getCreatedAt(){return createdAt;}
}
