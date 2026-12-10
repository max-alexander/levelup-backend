package cl.duoc.levelup.dto;

import jakarta.validation.constraints.*;

public record ReviewRequest(
        @NotNull Long gameId,
        @NotNull @Min(value = 1, message = "Elige entre 1 y 5 estrellas.") @Max(value = 5, message = "Elige entre 1 y 5 estrellas.") Integer rating,
        @NotBlank @Size(min = 10, max = 300, message = "El comentario debe tener entre 10 y 300 caracteres.") String comment) {
}
