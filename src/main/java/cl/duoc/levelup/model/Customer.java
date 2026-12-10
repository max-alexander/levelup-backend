package cl.duoc.levelup.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

/** Datos del comprador copiados en la orden (la orden puede ser de un invitado). */
@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {
    @Column(name = "customer_name")
    private String name;
    @Column(name = "customer_last_name")
    private String lastName;
    @Column(name = "customer_email")
    private String email;
}
