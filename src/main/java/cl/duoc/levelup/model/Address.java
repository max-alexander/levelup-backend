package cl.duoc.levelup.model;

import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Address {
    private String street;
    private String apartment;
    private String region;
    private String comuna;
    private String notes;
}
