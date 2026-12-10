package cl.duoc.levelup;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserAndReviewControllerTest extends ApiTestSupport {

    @Test
    void soloAdminAdministraUsuarios() throws Exception {
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        mvc.perform(bearer(get("/api/users"), userToken())).andExpect(status().isForbidden());
        mvc.perform(bearer(get("/api/users"), adminToken())).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void crudDeUsuarioYLaNuevaClaveFunciona() throws Exception {
        String admin = adminToken();
        var body = Map.of("name", "Bastián", "lastName", "Muñoz", "email", "bastian@duoc.cl", "password", "clave1", "role", "usuario");
        String res = mvc.perform(bearer(withJson(post("/api/users"), body), admin))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(res).get("id").asLong();
        login("bastian@duoc.cl", "clave1");

        var edit = Map.of("name", "Bastián", "lastName", "Muñoz", "email", "bastian@duoc.cl", "role", "admin");
        mvc.perform(bearer(withJson(put("/api/users/" + id), edit), admin)).andExpect(jsonPath("$.role").value("admin"));
        login("bastian@duoc.cl", "clave1"); // la clave no cambia si viene vacía

        mvc.perform(bearer(get("/api/users/" + id + "/orders"), admin)).andExpect(status().isOk());
        mvc.perform(bearer(delete("/api/users/" + id), admin)).andExpect(status().isNoContent());
    }

    @Test
    void adminNoPuedeEliminarseASiMismo() throws Exception {
        mvc.perform(bearer(delete("/api/users/1"), adminToken())).andExpect(status().isBadRequest());
    }

    @Test
    void resenasPublicasYUnaPorUsuario() throws Exception {
        mvc.perform(get("/api/reviews").param("gameId", "11")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        var review = Map.of("gameId", 13, "rating", 5, "comment", "Muy divertido para jugar en familia.");
        mvc.perform(withJson(post("/api/reviews"), review)).andExpect(status().isUnauthorized());
        String user = userToken();
        mvc.perform(bearer(withJson(post("/api/reviews"), review), user))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.userName").value("Usuario C."));
        mvc.perform(bearer(withJson(post("/api/reviews"), review), user)).andExpect(status().isConflict());
    }

    @Test
    void resenaValidaEstrellasYLargo() throws Exception {
        mvc.perform(bearer(withJson(post("/api/reviews"), Map.of("gameId", 13, "rating", 6, "comment", "corto")), userToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.rating").exists())
                .andExpect(jsonPath("$.fields.comment").exists());
    }

    @Test
    void soloAdminModeraResenas() throws Exception {
        mvc.perform(bearer(delete("/api/reviews/1"), userToken())).andExpect(status().isForbidden());
        mvc.perform(bearer(delete("/api/reviews/1"), adminToken())).andExpect(status().isNoContent());
    }

    @Test
    void swaggerEstaDisponible() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.info.title").value("LEVEL/UP API"));
    }
}
