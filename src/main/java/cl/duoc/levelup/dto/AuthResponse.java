package cl.duoc.levelup.dto;

/** Respuesta de login/registro/renovación: token de acceso (corto) + token de renovación (largo). */
public record AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, UserDto user) {
}
