package com.moodboard.app.dto;

import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordRequest {
    @Email
    @NotBlank
    @Size(max = 254)
    private String email;

    /** Idioma do e-mail ("pt" ou "en"). Opcional; ausente = português. */
    @Size(max = 5)
    private String lang;
}
