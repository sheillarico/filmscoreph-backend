package com.filmscoreph.filmscoreph_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ChatRequest(
        @NotBlank @Size(max = 500) String message,
        @Valid @Size(max = 10) List<Turn> history) {

    public record Turn(
            @NotBlank String role,   // "user" or "model"
            @NotBlank @Size(max = 1000) String text) {}
}