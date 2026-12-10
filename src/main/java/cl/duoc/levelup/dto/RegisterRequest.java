package cl.duoc.levelup.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "El nombre es obligatorio.") @Size(max = 60) String name,
        @NotBlank(message = "El apellido es obligatorio.") @Size(max = 60) String lastName,
        @NotBlank @Email(message = "Correo no válido.") String email,
        @NotBlank @Size(min = 4, max = 60, message = "La contraseña debe tener entre 4 y 60 caracteres.") String password,
        @NotBlank(message = "La región es obligatoria.") String region,
        @NotBlank(message = "La comuna es obligatoria.") String comuna,
        String street) {
}
