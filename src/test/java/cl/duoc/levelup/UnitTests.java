package cl.duoc.levelup;

import cl.duoc.levelup.model.Game;
import cl.duoc.levelup.model.Role;
import cl.duoc.levelup.model.User;
import cl.duoc.levelup.security.JwtService;
import cl.duoc.levelup.service.PaymentGateway;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas unitarias puras (sin levantar Spring). */
class UnitTests {

    private static final String SECRET = "dGVzdC1zZWNyZXQtcGFyYS1wcnVlYmFzLWRlLWxldmVsdXAtYmFja2VuZC0xMjM0NTY=";

    @Test
    void pasarelaApruebaRechazaYValidaLargo() {
        PaymentGateway gateway = new PaymentGateway();
        assertThat(gateway.charge("4111 1111 1111 1111").approved()).isTrue();
        assertThat(gateway.charge("4000 0000 0000 0002").approved()).isFalse();
        assertThat(gateway.charge("1234").message()).contains("16 dígitos");
    }

    @Test
    void jwtContieneRolYSeVerifica() {
        JwtService jwt = new JwtService(SECRET, 15);
        User user = User.builder().id(7L).email("x@y.cl").role(Role.admin).build();
        var claims = jwt.parse(jwt.generateAccessToken(user)).orElseThrow();
        assertThat(claims.getSubject()).isEqualTo("7");
        assertThat(claims.get("role", String.class)).isEqualTo("admin");
    }

    @Test
    void jwtAlteradoOFirmadoConOtraClaveEsRechazado() {
        JwtService jwt = new JwtService(SECRET, 15);
        String token = jwt.generateAccessToken(User.builder().id(1L).email("a@b.cl").role(Role.usuario).build());
        String[] parts = token.split("\\.");
        String forgedPayload = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"sub\":\"1\",\"role\":\"admin\",\"iss\":\"levelup-api\"}".getBytes());
        assertThat(jwt.parse(parts[0] + "." + forgedPayload + "." + parts[2])).isEmpty(); // escalar a admin no funciona
        JwtService other = new JwtService("b3RyYS1jbGF2ZS1kaXN0aW50YS1wYXJhLWZpcm1hci10b2tlbnMtZGUtcHJ1ZWJhLTEyMzQ=", 15);
        assertThat(other.parse(token)).isEmpty();
    }

    @Test
    void jwtExpiradoEsRechazado() {
        JwtService jwt = new JwtService(SECRET, -1);
        String token = jwt.generateAccessToken(User.builder().id(1L).email("a@b.cl").role(Role.usuario).build());
        assertThat(jwt.parse(token)).isEmpty();
    }

    @Test
    void precioFinalAplicaDescuentoConTope() {
        assertThat(Game.builder().price(10000).discount(15).build().finalPrice()).isEqualTo(8500);
        assertThat(Game.builder().price(10000).discount(null).build().finalPrice()).isEqualTo(10000);
        assertThat(Game.builder().price(10000).discount(99).build().finalPrice()).isEqualTo(1000);
    }
}
