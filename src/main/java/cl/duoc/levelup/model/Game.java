package cl.duoc.levelup.model;

import jakarta.persistence.*;
import lombok.*;

/** Producto de la tienda (videojuego). */
@Entity
@Table(name = "games")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Game {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false, length = 40)
    private String platform;

    @Column(nullable = false)
    private Integer price;

    @Column(nullable = false)
    private Integer stock;

    private Double rating;

    @Column(length = 1000)
    private String description;

    @Column(length = 500)
    private String image;

    private boolean featured;

    /** Porcentaje de descuento de oferta (0 a 90). */
    private Integer discount;

    @Column(length = 20)
    private String source;

    /** Precio final aplicando el descuento de oferta. */
    public int finalPrice() {
        int pct = Math.min(90, Math.max(0, discount == null ? 0 : discount));
        return (int) Math.round(price * (1 - pct / 100.0));
    }
}
