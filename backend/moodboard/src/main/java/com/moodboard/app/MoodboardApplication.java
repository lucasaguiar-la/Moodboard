package com.moodboard.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.ZoneId;
import java.util.TimeZone;

@SpringBootApplication
public class MoodboardApplication {

	public static void main(String[] args) {
		// "Hoje" (atividades, listas, sequência) segue o fuso dos usuários, não o do servidor (UTC no Docker).
		// Sem isso, às 21h de Brasília o servidor já está no dia seguinte.
		String zone = System.getenv().getOrDefault("APP_TIMEZONE", "America/Sao_Paulo");
		TimeZone.setDefault(TimeZone.getTimeZone(ZoneId.of(zone)));
		SpringApplication.run(MoodboardApplication.class, args);
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
