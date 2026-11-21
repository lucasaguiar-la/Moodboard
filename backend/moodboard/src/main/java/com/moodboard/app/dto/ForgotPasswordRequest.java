package com.moodboard.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordRequest {
    @Email
    @NotBlank
    private String email;

    /** Idioma do e-mail ("pt" ou "en"). Opcional; ausente = português. */
    private String lang;
}
