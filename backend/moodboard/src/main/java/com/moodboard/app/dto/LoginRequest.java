package com.moodboard.app.dto;

import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @Email
    @NotBlank
    @Size(max = 254)
    private String email;
    @NotBlank
    @Size(max = 72)
    private String password;
}
