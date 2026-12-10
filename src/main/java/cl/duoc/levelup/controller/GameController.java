package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.GameDto;
import cl.duoc.levelup.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catálogo de videojuegos. Lectura pública; escritura solo admin.")
public class GameController {

    private final GameService gameService;

    @GetMapping
    @Operation(summary = "Listar productos")
    public List<GameDto> findAll() {
        return gameService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un producto")
    public GameDto findById(@PathVariable Long id) {
        return gameService.findById(id);
    }

    @GetMapping("/critical")
    @Operation(summary = "Productos con stock crítico (5 o menos)")
    public List<GameDto> critical() {
        return gameService.findCritical();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear producto (admin)")
    public GameDto create(@Valid @RequestBody GameDto dto) {
        return gameService.create(dto);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar producto (admin)")
    public GameDto update(@PathVariable Long id, @Valid @RequestBody GameDto dto) {
        return gameService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar producto (admin)")
    public void delete(@PathVariable Long id) {
        gameService.delete(id);
    }
}
