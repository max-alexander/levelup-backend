package cl.duoc.levelup.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

/** Datos del checkout. El precio NO viaja desde el cliente: el backend lo toma de la BD. */
public record CheckoutRequest(
        @NotEmpty(message = "El carrito está vacío.") List<@Valid CartLine> cart,
        String coupon,
        @NotNull @Valid CustomerDto customer,
        @NotNull @Valid AddressDto address,
        @NotNull @Valid Payment payment,
        Long retryOrderId) {

    public record CartLine(@NotNull Long id, @NotNull @Min(1) @Max(20) Integer quantity) {}

    public record Payment(@NotBlank @Pattern(regexp = "[\\d ]{13,23}", message = "Número de tarjeta no válido.") String cardNumber) {}
}
