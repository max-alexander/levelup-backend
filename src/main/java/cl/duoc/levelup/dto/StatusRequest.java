package cl.duoc.levelup.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StatusRequest(
        @NotBlank @Pattern(regexp = "pendiente|pagada|rechazada|enviada|entregada|cancelada", message = "Estado no válido.") String status) {
}
