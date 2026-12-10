package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.AddressDto;
import cl.duoc.levelup.dto.UserDto;
import cl.duoc.levelup.dto.UserRequest;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.Address;
import cl.duoc.levelup.model.Role;
import cl.duoc.levelup.model.User;
import cl.duoc.levelup.repository.RefreshTokenRepository;
import cl.duoc.levelup.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;

    public List<UserDto> findAll() {
        return users.findAll().stream().map(UserDto::from).toList();
    }

    public UserDto findById(Long id) {
        return UserDto.from(get(id));
    }

    @Transactional
    public UserDto create(UserRequest req) {
        if (req.password() == null || req.password().isBlank()) throw ApiException.badRequest("La contraseña es obligatoria.");
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw ApiException.conflict("El correo ya está registrado.");
        User user = User.builder()
                .name(AuthService.clean(req.name())).lastName(AuthService.clean(req.lastName())).email(email)
                .password(passwordEncoder.encode(req.password()))
                .role(req.role() == null ? Role.usuario : Role.valueOf(req.role()))
                .address(toAddress(req.address()))
                .build();
        return UserDto.from(users.save(user));
    }

    /** Edición desde el admin: puede cambiar el rol. */
    @Transactional
    public UserDto update(Long id, UserRequest req) {
        User user = applyCommon(get(id), req);
        if (req.role() != null) user.setRole(Role.valueOf(req.role()));
        return UserDto.from(user);
    }

    /** Edición del propio perfil: nunca cambia el rol. */
    @Transactional
    public UserDto updateProfile(Long id, UserRequest req) {
        return UserDto.from(applyCommon(get(id), req));
    }

    @Transactional
    public void delete(Long id, Long requesterId) {
        if (id.equals(requesterId)) throw ApiException.badRequest("No puedes eliminar tu propia cuenta.");
        User user = get(id);
        refreshTokens.deleteByUserId(id);
        users.delete(user);
    }

    private User applyCommon(User user, UserRequest req) {
        String email = req.email().trim().toLowerCase();
        users.findByEmailIgnoreCase(email).filter(other -> !other.getId().equals(user.getId()))
                .ifPresent(other -> { throw ApiException.conflict("El correo ya está registrado."); });
        user.setName(AuthService.clean(req.name()));
        user.setLastName(AuthService.clean(req.lastName()));
        user.setEmail(email);
        if (req.password() != null && !req.password().isBlank()) user.setPassword(passwordEncoder.encode(req.password()));
        if (req.address() != null) user.setAddress(toAddress(req.address()));
        return user;
    }

    private Address toAddress(AddressDto dto) {
        return dto == null ? new Address("", "", "", "", "") : dto.toEntity();
    }

    User get(Long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("El usuario"));
    }
}
