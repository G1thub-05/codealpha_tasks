package com.aeromeet.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record ChatMessage(String type, @NotBlank @Size(max=80) String author, @NotBlank @Size(max=4000) String text) {}
