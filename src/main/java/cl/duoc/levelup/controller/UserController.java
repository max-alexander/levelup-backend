package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.OrderDto;
import cl.duoc.levelup.dto.UserDto;
import cl.duoc.levelup.dto.UserRequest;
import cl.duoc.levelup.security.AuthUser;
import cl.duoc.levelup.service.OrderService;
import cl.duoc.levelup.service.UserService;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuarios", description = "Administración de usuarios (solo admin).")
public class UserController {

    private final UserService userService;
    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "Listar usuarios")
    public List<UserDto> findAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un usuario")
    public UserDto findById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @GetMapping("/{id}/orders")
    @Operation(summary = "Historial de compras de un usuario")
    public List<OrderDto> orders(@PathVariable Long id) {
        return orderService.findByUser(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear usuario")
    public UserDto create(@Valid @RequestBody UserRequest req) {
        return userService.create(req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario", description = "La contraseña es opcional: si viene vacía no se cambia.")
    public UserDto update(@PathVariable Long id, @Valid @RequestBody UserRequest req) {
        return userService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar usuario", description = "Un admin no puede eliminarse a sí mismo.")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser auth) {
        userService.delete(id, auth.id());
    }
}
