package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.User;

/** Usuario público: nunca incluye la contraseña. */
public record UserDto(Long id, String name, String lastName, String email, String role, AddressDto address) {
    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getName(), u.getLastName(), u.getEmail(), u.getRole().name(), AddressDto.from(u.getAddress()));
    }
}
