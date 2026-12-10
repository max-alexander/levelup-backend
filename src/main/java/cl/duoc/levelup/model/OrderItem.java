package cl.duoc.levelup.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/** Línea de la orden: guarda el precio pagado aunque el producto cambie después. */
@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {
    @Column(name = "game_id")
    private Long gameId;
    private String title;
    private String image;
    private String platform;
    private Integer price;
    private Integer quantity;
}
