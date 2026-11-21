package com.moodboard.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public void sendPasswordResetEmail(String to, String token, String lang) {
        String resetLink = frontendUrl + "/screen/reset-password.html?token=" + token;
        String[] content = buildResetEmail(lang, resetLink);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject(content[0]);
        message.setText(content[1]);
        mailSender.send(message);
    }

    /** Retorna {assunto, corpo} no idioma pedido ("en" ou, por padrão, português). */
    static String[] buildResetEmail(String lang, String resetLink) {
        if ("en".equalsIgnoreCase(lang)) {
            return new String[] {
                    "Reset your password - Moodboard",
                    "You requested a password reset.\n\n" +
                    "Click the link below to set a new password (valid for 30 minutes):\n" +
                    resetLink + "\n\n" +
                    "If you did not request this, you can ignore this email."
            };
        }
        return new String[] {
                "Redefinição de senha - Moodboard",
                "Você solicitou a redefinição da sua senha.\n\n" +
                "Clique no link abaixo para definir uma nova senha (válido por 30 minutos):\n" +
                resetLink + "\n\n" +
                "Se você não solicitou isso, ignore este e-mail."
        };
    }
}
