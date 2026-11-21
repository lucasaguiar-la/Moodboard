package com.moodboard.app.dto;

import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordRequest {
    @NotBlank
    @Size(max = 100)
    private String token;
    @NotBlank
    @Size(min = 8, max = 72, message = "a senha deve ter de 8 a 72 caracteres")
    private String newPassword;
}
