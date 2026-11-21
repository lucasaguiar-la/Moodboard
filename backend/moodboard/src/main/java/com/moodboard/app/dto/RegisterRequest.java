package com.moodboard.app.dto;

import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    @Size(max = 60)
    private String firstName;
    @NotBlank
    @Size(max = 60)
    private String lastName;
    @Email
    @NotBlank
    @Size(max = 254)
    private String email;
    @NotBlank
    @Size(min = 8, max = 72, message = "a senha deve ter de 8 a 72 caracteres")
    private String password;
}
