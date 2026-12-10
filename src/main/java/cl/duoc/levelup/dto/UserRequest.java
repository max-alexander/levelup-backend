package cl.duoc.levelup.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

/** Alta/edición de usuario desde el panel admin o el perfil. La contraseña es opcional al editar. */
public record UserRequest(
        @NotBlank(message = "El nombre es obligatorio.") @Size(max = 60) String name,
        @Size(max = 60) String lastName,
        @NotBlank @Email(message = "Correo no válido.") @Size(max = 120) String email,
        @Size(min = 4, max = 60, message = "La contraseña debe tener entre 4 y 60 caracteres.") String password,
        @Pattern(regexp = "admin|usuario", message = "Rol no válido.") String role,
        @Valid AddressDto address) {
}
