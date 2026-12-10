package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.Game;
import jakarta.validation.constraints.*;

/** Producto tal como lo consume el frontend: la categoría viaja por su nombre. */
public record GameDto(
        Long id,
        @NotBlank(message = "El título es obligatorio.") @Size(min = 2, max = 120) String title,
        @NotBlank(message = "La categoría es obligatoria.") String category,
        @NotBlank(message = "La plataforma es obligatoria.") @Pattern(regexp = "PlayStation|Xbox|Nintendo Switch", message = "Plataforma no válida.") String platform,
        @NotNull @Min(value = 1, message = "El precio debe ser mayor a 0.") Integer price,
        @NotNull @Min(value = 0, message = "El stock no puede ser negativo.") Integer stock,
        @DecimalMin("0.0") @DecimalMax("5.0") Double rating,
        @Size(max = 1000) String description,
        @Size(max = 500) String image,
        Boolean featured,
        @Min(0) @Max(90) Integer discount,
        String source) {

    public static GameDto from(Game g) {
        return new GameDto(g.getId(), g.getTitle(), g.getCategory().getName(), g.getPlatform(), g.getPrice(), g.getStock(),
                g.getRating(), g.getDescription(), g.getImage(), g.isFeatured(), g.getDiscount(), g.getSource());
    }
}
