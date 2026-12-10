package cl.duoc.levelup;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest extends ApiTestSupport {

    @Test
    void loginDevuelveTokensYUsuarioSinPassword() throws Exception {
        JsonNode res = login("admin@game.com", "123456");
        assertThat(res.get("accessToken").asText()).contains(".");
        assertThat(res.get("refreshToken").asText()).isNotBlank();
        assertThat(res.get("tokenType").asText()).isEqualTo("Bearer");
        assertThat(res.at("/user/role").asText()).isEqualTo("admin");
        assertThat(res.get("user").has("password")).isFalse();
    }

    @Test
    void loginConClaveIncorrectaResponde401() throws Exception {
        mvc.perform(withJson(post("/api/auth/login"), Map.of("email", "admin@game.com", "password", "mala")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Correo o contraseña incorrectos."));
    }

    @Test
    void loginValidaFormatoDelCorreo() throws Exception {
        mvc.perform(withJson(post("/api/auth/login"), Map.of("email", "no-es-correo", "password", "123456")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.email").exists());
    }

    @Test
    void registroCreaClienteYNoPermiteCorreoDuplicado() throws Exception {
        var body = Map.of("name", "Ana", "lastName", "Rojas", "email", "ana@duoc.cl", "password", "clave123",
                "region", "Región Metropolitana", "comuna", "Maipú");
        mvc.perform(withJson(post("/api/auth/register"), body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("usuario"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
        mvc.perform(withJson(post("/api/auth/register"), body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("El correo ya está registrado."));
    }

    @Test
    void refreshRotaElTokenYElAnteriorQuedaInvalido() throws Exception {
        String refresh = login("user@game.com", "123456").get("refreshToken").asText();
        String body = mvc.perform(withJson(post("/api/auth/refresh"), Map.of("refreshToken", refresh)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(json.readTree(body).get("refreshToken").asText()).isNotEqualTo(refresh);
        mvc.perform(withJson(post("/api/auth/refresh"), Map.of("refreshToken", refresh)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevocaElRefreshToken() throws Exception {
        String refresh = login("user@game.com", "123456").get("refreshToken").asText();
        mvc.perform(withJson(post("/api/auth/logout"), Map.of("refreshToken", refresh))).andExpect(status().isNoContent());
        mvc.perform(withJson(post("/api/auth/refresh"), Map.of("refreshToken", refresh))).andExpect(status().isUnauthorized());
    }

    @Test
    void meRequiereTokenValido() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(bearer(get("/api/auth/me"), "token.falso.123")).andExpect(status().isUnauthorized());
        mvc.perform(bearer(get("/api/auth/me"), userToken()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("user@game.com"));
    }

    @Test
    void editarPerfilNoPermiteCambiarRol() throws Exception {
        var body = Map.of("name", "Usuario", "lastName", "Editado", "email", "user@game.com", "role", "admin");
        mvc.perform(bearer(withJson(put("/api/auth/me"), body), userToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Editado"))
                .andExpect(jsonPath("$.role").value("usuario"));
    }
}
