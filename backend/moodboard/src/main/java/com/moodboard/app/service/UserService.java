package com.moodboard.app.service;

import com.moodboard.app.dto.ForgotPasswordRequest;
import com.moodboard.app.dto.LoginRequest;
import com.moodboard.app.dto.LoginResponse;
import com.moodboard.app.dto.MessageResponse;
import com.moodboard.app.dto.RegisterRequest;
import com.moodboard.app.dto.RegisterResponse;
import com.moodboard.app.dto.ResetPasswordRequest;
import com.moodboard.app.model.User;
import com.moodboard.app.repository.UserRepository;
import com.moodboard.app.util.JwtUtil;
import com.moodboard.app.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EmailService emailService;

    @Autowired
    private LoginAttemptService loginAttempts;

    /** Hash descartável usado para gastar o mesmo tempo quando o e-mail não existe. */
    private String dummyHash;

    @PostConstruct
    void init() {
        dummyHash = passwordEncoder.encode("moodboard-dummy-password");
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    @Value("${app.reset-token-expiration-minutes}")
    private long resetTokenExpirationMinutes;

    public RegisterResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw ApiException.conflict("E-mail já cadastrado.");
        }
        User newUser = new User();
        newUser.setFirstName(request.getFirstName());
        newUser.setLastName(request.getLastName());
        newUser.setEmail(email);
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        User saved = userRepository.save(newUser);
        return new RegisterResponse(saved.getId(), saved.getFirstName(), saved.getLastName());
    }

    public LoginResponse login(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (loginAttempts.isLocked(email)) {
            throw ApiException.tooManyRequests("Muitas tentativas. Tente novamente em alguns minutos.");
        }
        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        boolean valid = passwordEncoder.matches(request.getPassword(), user != null ? user.getPassword() : dummyHash);
        if (user == null || !valid) {
            loginAttempts.recordFailure(email);
            throw ApiException.unauthorized("Credenciais inválidas.");
        }
        loginAttempts.recordSuccess(email);
        String token = jwtUtil.generateToken(user, request.isRememberMe());
        return new LoginResponse(token, user.getId(), user.getFirstName(), user.getLastName());
    }

    public User findUser(int id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado com o id: " + id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmailIgnoreCase(normalizeEmail(request.getEmail())).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExpiry(Instant.now().plus(resetTokenExpirationMinutes, ChronoUnit.MINUTES));
            userRepository.save(user);
            try {
                emailService.sendPasswordResetEmail(user.getEmail(), token, request.getLang());
            } catch (Exception e) {
                // Falha de envio não pode vazar diferença de comportamento entre e-mail existente/inexistente.
            }
        });
        return new MessageResponse("Se o e-mail informado estiver cadastrado, um link de redefinição foi enviado.");
    }

    public MessageResponse resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetToken(request.getToken())
                .orElseThrow(() -> ApiException.badRequest("Token inválido ou expirado."));

        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(Instant.now())) {
            throw ApiException.badRequest("Token inválido ou expirado.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
        return new MessageResponse("Senha redefinida com sucesso.");
    }

}

