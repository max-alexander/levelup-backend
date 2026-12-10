package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.Address;
import jakarta.validation.constraints.Size;

public record AddressDto(
        @Size(max = 120) String street,
        @Size(max = 60) String apartment,
        @Size(max = 80) String region,
        @Size(max = 80) String comuna,
        @Size(max = 200) String notes) {

    public static AddressDto from(Address a) {
        return a == null ? null : new AddressDto(a.getStreet(), a.getApartment(), a.getRegion(), a.getComuna(), a.getNotes());
    }

    public Address toEntity() {
        return new Address(street, apartment, region, comuna, notes);
    }
}
