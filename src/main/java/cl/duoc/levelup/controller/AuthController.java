package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.*;
import cl.duoc.levelup.security.AuthUser;
import cl.duoc.levelup.service.AuthService;
import cl.duoc.levelup.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Login, registro, renovación de tokens JWT y perfil")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve un access token JWT (15 min) y un refresh token (7 días).")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar cliente", description = "Crea un usuario con rol 'usuario' y deja la sesión iniciada.")
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar tokens", description = "Cambia un refresh token válido por un par nuevo (el anterior queda revocado).")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest req) {
        return authService.refresh(req.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cerrar sesión", description = "Revoca el refresh token.")
    public void logout(@Valid @RequestBody RefreshRequest req) {
        authService.logout(req.refreshToken());
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Usuario en sesión")
    public UserDto me(@AuthenticationPrincipal AuthUser auth) {
        return userService.findById(auth.id());
    }

    @PutMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Editar mi perfil", description = "No permite cambiar el rol.")
    public UserDto updateMe(@AuthenticationPrincipal AuthUser auth, @Valid @RequestBody UserRequest req) {
        return userService.updateProfile(auth.id(), req);
    }
}
