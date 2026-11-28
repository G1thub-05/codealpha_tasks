package com.aeromeet.dto;
import java.time.Instant;
public record SharedFileResponse(Long id,String originalName,String contentType,long size,String uploadedBy,Instant createdAt) {}
