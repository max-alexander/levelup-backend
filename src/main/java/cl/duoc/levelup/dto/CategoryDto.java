package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryDto(
        Long id,
        @NotBlank(message = "El nombre es obligatorio.") @Size(min = 3, max = 60) String name,
        @Size(max = 255) String description,
        @Size(max = 60) String icon) {

    public static CategoryDto from(Category c) {
        return new CategoryDto(c.getId(), c.getName(), c.getDescription(), c.getIcon());
    }
}
