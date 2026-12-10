package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.ReviewDto;
import cl.duoc.levelup.dto.ReviewRequest;
import cl.duoc.levelup.security.AuthUser;
import cl.duoc.levelup.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reseñas", description = "Lectura pública, publicar con sesión, moderar solo admin.")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    @Operation(summary = "Listar reseñas", description = "Filtra por producto con ?gameId=")
    public List<ReviewDto> find(@RequestParam(required = false) Long gameId) {
        return reviewService.find(gameId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Publicar reseña", description = "Una por usuario y producto.")
    public ReviewDto create(@Valid @RequestBody ReviewRequest req, @AuthenticationPrincipal AuthUser auth) {
        return reviewService.create(req, auth);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar reseña (admin)")
    public void delete(@PathVariable Long id) {
        reviewService.delete(id);
    }
}
