package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.CheckoutRequest;
import cl.duoc.levelup.dto.OrderDto;
import cl.duoc.levelup.dto.StatusRequest;
import cl.duoc.levelup.security.AuthUser;
import cl.duoc.levelup.service.OrderService;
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
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Órdenes", description = "Checkout, historial y administración de órdenes.")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Realizar compra", description = "Funciona como invitado o con sesión. La tarjeta 4000 0000 0000 0002 siempre se rechaza.")
    public OrderDto checkout(@Valid @RequestBody CheckoutRequest req) {
        return orderService.checkout(req);
    }

    @GetMapping("/mine")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Mis compras")
    public List<OrderDto> mine(@AuthenticationPrincipal AuthUser auth) {
        return orderService.findByUser(auth.id());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver una orden", description = "Admin: cualquiera. Cliente: las suyas. Invitado: indicando ?code=")
    public OrderDto findById(@PathVariable Long id, @RequestParam(required = false) String code) {
        return orderService.findVisible(id, code);
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar todas las órdenes (admin)")
    public List<OrderDto> findAll() {
        return orderService.findAll();
    }

    @PatchMapping("/{id}/status")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cambiar estado de una orden (admin)")
    public OrderDto updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        return orderService.updateStatus(id, req.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar orden (admin)")
    public void delete(@PathVariable Long id) {
        orderService.delete(id);
    }
}
