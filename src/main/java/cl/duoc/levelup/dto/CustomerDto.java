package cl.duoc.levelup.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerDto(
        @NotBlank(message = "El nombre es obligatorio.") @Size(max = 60) String name,
        @NotBlank(message = "El apellido es obligatorio.") @Size(max = 60) String lastName,
        @NotBlank @Email(message = "Correo no válido.") String email) {
}
