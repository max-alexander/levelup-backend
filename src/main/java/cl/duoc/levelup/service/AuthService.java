package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.*;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.Address;
import cl.duoc.levelup.model.RefreshToken;
import cl.duoc.levelup.model.Role;
import cl.duoc.levelup.model.User;
import cl.duoc.levelup.repository.RefreshTokenRepository;
import cl.duoc.levelup.repository.UserRepository;
import cl.duoc.levelup.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Login, registro y renovación de tokens.
 * - Access token: JWT de vida corta (15 min por defecto) que se envía en cada petición.
 * - Refresh token: valor aleatorio guardado en BD (7 días). Se rota en cada renovación y se revoca al cerrar sesión.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.jwt.refresh-days:7}")
    private long refreshDays;

    @Transactional
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmailIgnoreCase(req.email().trim())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("bad credentials"));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw ApiException.conflict("El correo ya está registrado.");
        User user = users.save(User.builder()
                .name(clean(req.name())).lastName(clean(req.lastName())).email(email)
                .password(passwordEncoder.encode(req.password())).role(Role.usuario)
                .address(new Address(clean(req.street()), "", req.region(), req.comuna(), ""))
                .build());
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(String token) {
        RefreshToken stored = refreshTokens.findByToken(token)
                .orElseThrow(() -> ApiException.unauthorized("Sesión no válida. Inicia sesión nuevamente."));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw ApiException.unauthorized("La sesión expiró. Inicia sesión nuevamente.");
        }
        stored.setRevoked(true); // rotación: cada refresh token sirve una sola vez
        return issueTokens(stored.getUser());
    }

    @Transactional
    public void logout(String token) {
        refreshTokens.findByToken(token).ifPresent(t -> t.setRevoked(true));
    }

    private AuthResponse issueTokens(User user) {
        RefreshToken refresh = refreshTokens.save(RefreshToken.builder()
                .token(UUID.randomUUID() + "." + UUID.randomUUID())
                .user(user)
                .expiresAt(Instant.now().plus(refreshDays, ChronoUnit.DAYS))
                .build());
        return new AuthResponse(jwtService.generateAccessToken(user), refresh.getToken(), "Bearer",
                jwtService.getAccessSeconds(), UserDto.from(user));
    }

    static String clean(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }
}
