package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.OrderItem;

/** Línea de orden con la misma forma que usa el carrito del frontend (id = id del producto). */
public record OrderItemDto(Long id, String title, String image, String platform, Integer price, Integer quantity) {
    public static OrderItemDto from(OrderItem i) {
        return new OrderItemDto(i.getGameId(), i.getTitle(), i.getImage(), i.getPlatform(), i.getPrice(), i.getQuantity());
    }
}
